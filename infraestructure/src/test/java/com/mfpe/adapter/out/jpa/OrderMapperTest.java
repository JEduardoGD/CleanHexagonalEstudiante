package com.mfpe.adapter.out.jpa;

import com.mfpe.adapter.out.jpa.entity.OrderItemJpaEntity;
import com.mfpe.adapter.out.jpa.entity.OrderJpaEntity;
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
import static org.junit.jupiter.api.Assertions.assertSame;

class OrderMapperTest {

    private static final String ORDER_ID = "00000000-0000-0000-0000-000000000001";
    private static final LocalDateTime CREATED_AT = LocalDateTime.of(2026, 1, 15, 10, 30);

    private final OrderMapper mapper = new OrderMapper();

    @Test
    void toJpa_shouldMapAllOrderFields() {
        // Arrange
        Order order = createOrder();

        // Act
        OrderJpaEntity entity = mapper.toJpa(order);

        // Assert
        assertEquals(ORDER_ID, entity.getId());
        assertEquals("customer-1", entity.getCustomerId());
        assertEquals(OrderStatus.PENDING, entity.getStatus());
        assertEquals(0, entity.getTotalAmount().compareTo(new BigDecimal("21.00")));
        assertEquals("EUR", entity.getTotalCurrency());
        assertEquals(CREATED_AT, entity.getCreatedAt());
    }

    @Test
    void toJpa_shouldMapAllItemFields() {
        // Arrange
        Order order = createOrder();

        // Act
        OrderJpaEntity entity = mapper.toJpa(order);

        // Assert
        assertEquals(1, entity.getItems().size());
        OrderItemJpaEntity itemEntity = entity.getItems().getFirst();
        assertEquals("product-1", itemEntity.getProductId());
        assertEquals("Product One", itemEntity.getProductName());
        assertEquals(2, itemEntity.getQuantity());
        assertEquals(0, itemEntity.getUnitPrice().compareTo(new BigDecimal("10.50")));
        assertEquals("EUR", itemEntity.getCurrency());
    }

    @Test
    void toJpa_shouldSetParentOrderOnEachItem() {
        // Arrange
        Order order = createOrder();

        // Act
        OrderJpaEntity entity = mapper.toJpa(order);

        // Assert
        assertSame(entity, entity.getItems().getFirst().getOrder());
    }

    @Test
    void toJpa_shouldLeaveTotalFieldsNull_whenTotalIsNull() {
        // Arrange
        Order order = createOrderWithoutTotal();

        // Act
        OrderJpaEntity entity = mapper.toJpa(order);

        // Assert
        assertNull(entity.getTotalAmount());
        assertNull(entity.getTotalCurrency());
    }

    @Test
    void toDomain_shouldMapAllOrderFields() {
        // Arrange
        OrderJpaEntity entity = createOrderJpaEntity();

        // Act
        Order order = mapper.toDomain(entity);

        // Assert
        assertEquals(OrderId.of(ORDER_ID), order.getId());
        assertEquals("customer-1", order.getCustomerId());
        assertEquals(OrderStatus.PENDING, order.getStatus());
        assertEquals(0, order.getTotal().amount().compareTo(new BigDecimal("21.00")));
        assertEquals("EUR", order.getTotal().currency());
        assertEquals(CREATED_AT, order.getCreatedAt());
        assertEquals(1, order.getItems().size());
    }

    @Test
    void toDomain_shouldMapAllItemFields() {
        // Arrange
        OrderJpaEntity entity = createOrderJpaEntity();

        // Act
        Order order = mapper.toDomain(entity);

        // Assert
        OrderItem item = order.getItems().getFirst();
        assertEquals("product-1", item.getProductId());
        assertEquals("Product One", item.getProductName());
        assertEquals(2, item.getQuantity());
        assertEquals(0, item.getUnitPrice().amount().compareTo(new BigDecimal("10.50")));
        assertEquals("EUR", item.getUnitPrice().currency());
    }

    @Test
    void toDomain_shouldReturnNullTotal_whenAmountIsNull() {
        // Arrange
        OrderJpaEntity entity = createOrderJpaEntity();
        entity.setTotalAmount(null);

        // Act
        Order order = mapper.toDomain(entity);

        // Assert
        assertNull(order.getTotal());
    }

    @Test
    void toDomain_shouldReturnNullTotal_whenCurrencyIsNull() {
        // Arrange
        OrderJpaEntity entity = createOrderJpaEntity();
        entity.setTotalCurrency(null);

        // Act
        Order order = mapper.toDomain(entity);

        // Assert
        assertNull(order.getTotal());
    }

    @Test
    void toJpaAndBack_shouldPreserveOrderData() {
        // Arrange
        Order original = createOrder();

        // Act
        Order result = mapper.toDomain(mapper.toJpa(original));

        // Assert
        assertEquals(original.getId(), result.getId());
        assertEquals(original.getCustomerId(), result.getCustomerId());
        assertEquals(original.getStatus(), result.getStatus());
        assertEquals(0, result.getTotal().amount().compareTo(original.getTotal().amount()));
        assertEquals(original.getTotal().currency(), result.getTotal().currency());
        assertEquals(original.getCreatedAt(), result.getCreatedAt());
        assertEquals(original.getItems().size(), result.getItems().size());

        OrderItem originalItem = original.getItems().getFirst();
        OrderItem resultItem = result.getItems().getFirst();
        assertEquals(originalItem.getProductId(), resultItem.getProductId());
        assertEquals(originalItem.getProductName(), resultItem.getProductName());
        assertEquals(originalItem.getQuantity(), resultItem.getQuantity());
        assertEquals(0, resultItem.getUnitPrice().amount().compareTo(originalItem.getUnitPrice().amount()));
        assertEquals(originalItem.getUnitPrice().currency(), resultItem.getUnitPrice().currency());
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

    private OrderJpaEntity createOrderJpaEntity() {
        OrderJpaEntity entity = new OrderJpaEntity();
        entity.setId(ORDER_ID);
        entity.setCustomerId("customer-1");
        entity.setStatus(OrderStatus.PENDING);
        entity.setTotalAmount(new BigDecimal("21.00"));
        entity.setTotalCurrency("EUR");
        entity.setCreatedAt(CREATED_AT);
        OrderItemJpaEntity item = createOrderItemJpaEntity();
        item.setOrder(entity);
        entity.setItems(List.of(item));
        return entity;
    }

    private OrderItemJpaEntity createOrderItemJpaEntity() {
        OrderItemJpaEntity item = new OrderItemJpaEntity();
        item.setProductId("product-1");
        item.setProductName("Product One");
        item.setQuantity(2);
        item.setUnitPrice(new BigDecimal("10.50"));
        item.setCurrency("EUR");
        return item;
    }
}
