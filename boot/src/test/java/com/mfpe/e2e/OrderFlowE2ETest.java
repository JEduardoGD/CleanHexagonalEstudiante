package com.mfpe.e2e;

import com.mfpe.adapter.in.rest.dto.AddItemRequest;
import com.mfpe.adapter.in.rest.dto.CreateOrderRequest;
import com.mfpe.adapter.in.rest.dto.OrderResponse;
import com.mfpe.config.TestSecurityConfig;
import com.mfpe.model.enums.OrderStatus;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.TestRestTemplate;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureTestRestTemplate;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureTestRestTemplate
@Import(TestSecurityConfig.class)
public class OrderFlowE2ETest {

    @Autowired
    private TestRestTemplate testRestTemplate;


    /*
     * Flujo completo: crear la orden > agregar un item > pagar la orden.
     */
    @Test
    void fullOrderFlow_createAddItemAndPay(){
        // 1. create order
        ResponseEntity<OrderResponse> createResponse = testRestTemplate.postForEntity("/api/orders",
                new CreateOrderRequest("customer-1"),
                OrderResponse.class);

        assertEquals(HttpStatus.CREATED, createResponse.getStatusCode());
        OrderResponse created = createResponse.getBody();
        assertNotNull(created);
        assertNotNull(created.id());
        assertEquals("customer-1", created.customerId());
        assertEquals(OrderStatus.PENDING, created.status());
        assertTrue(created.items().isEmpty());

        String orderId = created.id();

        // 2. add item
        ResponseEntity<OrderResponse> addItemResponse = testRestTemplate.postForEntity("/api/orders/" + orderId + "/items",
                new AddItemRequest("item-1",
                        "Tarro de leche",
                        2, new BigDecimal("10.00"),
                        "EUR"),
                OrderResponse.class);

        assertEquals(HttpStatus.OK, addItemResponse.getStatusCode());
        OrderResponse withItem = addItemResponse.getBody();
        assertNotNull(withItem);
        assertEquals(1, withItem.items().size());
        assertEquals("item-1", withItem.items().getFirst().productId());
        assertEquals("Tarro de leche", withItem.items().getFirst().productName());
        assertEquals(2, withItem.items().getFirst().quantity());
        assertEquals(OrderStatus.PENDING, withItem.status());

        // 3. pay order

        ResponseEntity<Void> payResponse = testRestTemplate.postForEntity("/api/orders/" + orderId + "/pay",
                null,
                Void.class);

        assertEquals(HttpStatus.NO_CONTENT, payResponse.getStatusCode());

    }

}
