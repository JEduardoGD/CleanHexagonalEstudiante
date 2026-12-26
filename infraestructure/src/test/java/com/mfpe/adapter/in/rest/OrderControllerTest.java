package com.mfpe.adapter.in.rest;

import com.mfpe.adapter.in.rest.dto.AddItemRequest;
import com.mfpe.adapter.in.rest.dto.CreateOrderRequest;
import com.mfpe.adapter.in.rest.dto.OrderResponse;
import com.mfpe.adapter.in.rest.dto.OrderResponseMapper;
import com.mfpe.command.AddItemToOrderCommand;
import com.mfpe.command.CreateOrderCommand;
import com.mfpe.model.entity.Order;
import com.mfpe.model.enums.OrderStatus;
import com.mfpe.model.vo.Money;
import com.mfpe.model.vo.OrderId;
import com.mfpe.port.in.AddItemToOrderUseCase;
import com.mfpe.port.in.CancelOrderUseCase;
import com.mfpe.port.in.CreateOrderUseCase;
import com.mfpe.port.in.PayOrderUseCase;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.math.BigDecimal;
import java.net.URI;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderControllerTest {

    private static final String ORDER_ID = "00000000-0000-0000-0000-000000000001";
    private static final LocalDateTime CREATED_AT = LocalDateTime.of(2026, 1, 15, 10, 30);

    @Mock
    private CreateOrderUseCase createOrderUseCase;

    @Mock
    private AddItemToOrderUseCase addItemToOrderUseCase;

    @Mock
    private PayOrderUseCase payOrderUseCase;

    @Mock
    private CancelOrderUseCase cancelOrderUseCase;

    @Mock
    private OrderResponseMapper responseMapper;

    @InjectMocks
    private OrderController controller;

    @Test
    void createOrder_shouldReturn201WithLocationAndBody() {
        // Arrange
        Order order = createOrder();
        OrderResponse expectedResponse = createOrderResponse();
        when(createOrderUseCase.createOrder(any(CreateOrderCommand.class))).thenReturn(order);
        when(responseMapper.toResponse(order)).thenReturn(expectedResponse);

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setScheme("http");
        request.setServerName("localhost");
        request.setServerPort(8080);
        request.setRequestURI("/api/orders");
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));

        try {
            // Act
            ResponseEntity<OrderResponse> response = controller.createOrder(new CreateOrderRequest("customer-1"));

            // Assert
            assertEquals(HttpStatus.CREATED, response.getStatusCode());
            assertEquals(URI.create("http://localhost:8080/api/orders/" + ORDER_ID),
                    response.getHeaders().getLocation());
            assertSame(expectedResponse, response.getBody());

            ArgumentCaptor<CreateOrderCommand> commandCaptor = ArgumentCaptor.forClass(CreateOrderCommand.class);
            verify(createOrderUseCase).createOrder(commandCaptor.capture());
            assertEquals("customer-1", commandCaptor.getValue().customerId());
            verify(responseMapper).toResponse(order);
        } finally {
            RequestContextHolder.resetRequestAttributes();
        }
    }

    @Test
    void addItem_shouldReturn200WithMappedBody() {
        // Arrange
        Order order = createOrder();
        OrderResponse expectedResponse = createOrderResponse();
        when(addItemToOrderUseCase.addItem(any(AddItemToOrderCommand.class))).thenReturn(order);
        when(responseMapper.toResponse(order)).thenReturn(expectedResponse);

        AddItemRequest request = new AddItemRequest("product-1", "Product One", 2,
                new BigDecimal("10.50"), "EUR");

        // Act
        ResponseEntity<OrderResponse> response = controller.addItem(ORDER_ID, request);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertSame(expectedResponse, response.getBody());

        ArgumentCaptor<AddItemToOrderCommand> commandCaptor = ArgumentCaptor.forClass(AddItemToOrderCommand.class);
        verify(addItemToOrderUseCase).addItem(commandCaptor.capture());
        AddItemToOrderCommand command = commandCaptor.getValue();
        assertEquals(ORDER_ID, command.orderId());
        assertEquals("product-1", command.productId());
        assertEquals("Product One", command.productName());
        assertEquals(2, command.quantity());
        assertEquals(0, command.unitPrice().compareTo(new BigDecimal("10.50")));
        assertEquals("EUR", command.currency());
        verify(responseMapper).toResponse(order);
    }

    @Test
    void payOrder_shouldReturn204() {
        // Act
        ResponseEntity<Void> response = controller.payOrder(ORDER_ID);

        // Assert
        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        assertNull(response.getBody());
        verify(payOrderUseCase).payOrder(ORDER_ID);
    }

    @Test
    void cancelOrder_shouldReturn204() {
        // Act
        ResponseEntity<Void> response = controller.cancelOrder(ORDER_ID);

        // Assert
        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        assertNull(response.getBody());
        verify(cancelOrderUseCase).cancelOrder(ORDER_ID);
    }

    private Order createOrder() {
        return Order.reconstitute(
                OrderId.of(ORDER_ID),
                "customer-1",
                OrderStatus.PENDING,
                Money.of(new BigDecimal("21.00"), "EUR"),
                CREATED_AT,
                List.of()
        );
    }

    private OrderResponse createOrderResponse() {
        return new OrderResponse(
                ORDER_ID,
                "customer-1",
                OrderStatus.PENDING,
                new BigDecimal("21.00"),
                "EUR",
                CREATED_AT,
                List.of()
        );
    }
}
