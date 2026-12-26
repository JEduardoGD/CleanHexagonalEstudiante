package com.mfpe.adapter.in.rest.dto;

import com.mfpe.model.entity.Order;
import com.mfpe.model.entity.OrderItem;
import com.mfpe.model.enums.OrderStatus;
import com.mfpe.model.vo.Money;
import com.mfpe.model.vo.OrderId;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OrderResponseMapperTest {

    private static final String ORDER_ID = "00000000-0000-0000-0000-000000000001";
    private static final LocalDateTime CREATED_AT = LocalDateTime.of(2026, 1, 15, 10, 30);

    private final OrderResponseMapper mapper = new OrderResponseMapper();

    @Test
    void toResponse_shouldMapOrderFields() {
        // Arrange
        Order order = createOrder();

        // Act
        OrderResponse response = mapper.toResponse(order);

        // Assert
        assertEquals(ORDER_ID, response.id());
        assertEquals("customer-1", response.customerId());
        assertEquals(OrderStatus.PENDING, response.status());
        assertEquals(0, response.totalAmount().compareTo(new BigDecimal("21.00")));
        assertEquals("EUR", response.totalCurrency());
        assertEquals(CREATED_AT, response.createdAt());
    }

    @Test
    void toResponse_shouldMapItemsIncludingDerivedSubtotal() {
        // Arrange
        Order order = createOrder();

        // Act
        OrderResponse response = mapper.toResponse(order);

        // Assert
        assertEquals(1, response.items().size());
        OrderItemResponse itemResponse = response.items().getFirst();
        assertEquals("product-1", itemResponse.productId());
        assertEquals("Product One", itemResponse.productName());
        assertEquals(2, itemResponse.quantity());
        assertEquals(0, itemResponse.unitPrice().compareTo(new BigDecimal("10.50")));
        assertEquals(0, itemResponse.subtotal().compareTo(new BigDecimal("21.00")));
        assertEquals("EUR", itemResponse.currency());
    }

    @Test
    void toResponse_shouldReturnNullTotal_whenOrderTotalIsNull() {
        // Arrange
        Order order = createOrderWithoutTotal();

        // Act
        OrderResponse response = mapper.toResponse(order);

        // Assert
        assertNull(response.totalAmount());
        assertNull(response.totalCurrency());
    }

    @Test
    void toResponse_shouldReturnEmptyItems_whenOrderHasNoItems() {
        // Arrange
        Order order = Order.reconstitute(
                OrderId.of(ORDER_ID),
                "customer-1",
                OrderStatus.PENDING,
                null,
                CREATED_AT,
                List.of()
        );

        // Act
        OrderResponse response = mapper.toResponse(order);

        // Assert
        assertTrue(response.items().isEmpty());
    }

    private Order createOrder() {
        return Order.reconstitute(
                OrderId.of(ORDER_ID),
                "customer-1",
                OrderStatus.PENDING,
                Money.of(new BigDecimal("21.00"), "EUR"),
                CREATED_AT,
                List.of(createOrderItem())
        );
    }

    private Order createOrderWithoutTotal() {
        return Order.reconstitute(
                OrderId.of(ORDER_ID),
                "customer-1",
                OrderStatus.PENDING,
                null,
                CREATED_AT,
                List.of(createOrderItem())
        );
    }

    private OrderItem createOrderItem() {
        return new OrderItem("product-1", "Product One", 2,
                Money.of(new BigDecimal("10.50"), "EUR"));
    }
}
