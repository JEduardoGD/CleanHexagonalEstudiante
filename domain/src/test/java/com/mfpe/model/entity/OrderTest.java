package com.mfpe.model.entity;

import com.mfpe.exception.EmptyOrderException;
import com.mfpe.exception.OrderAlreadyCancelledException;
import com.mfpe.exception.OrderAlreadyPaidException;
import com.mfpe.exception.OrderDomainException;
import com.mfpe.model.enums.OrderStatus;
import com.mfpe.model.vo.Money;
import com.mfpe.model.vo.OrderId;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OrderTest {

    @Test
    void should_create_pending_order_when_customer_id_is_valid() {
        Order order = Order.create("customer-1");

        assertEquals(OrderStatus.PENDING, order.getStatus());
        assertNotNull(order.getId());
        assertEquals("customer-1", order.getCustomerId());
        assertTrue(order.getItems().isEmpty());
        assertNull(order.getTotal());
        assertNotNull(order.getCreatedAt());
    }

    @Test
    void should_generate_different_ids_when_creating_two_orders() {
        Order first = Order.create("customer-1");
        Order second = Order.create("customer-2");

        assertNotEquals(first.getId(), second.getId());
    }

    @Test
    void should_throw_order_domain_exception_when_customer_id_is_null() {
        assertThrows(OrderDomainException.class, () -> Order.create(null));
    }

    @Test
    void should_throw_order_domain_exception_when_customer_id_is_blank() {
        assertThrows(OrderDomainException.class, () -> Order.create("   "));
    }

    @Test
    void should_reconstitute_order_when_all_fields_are_valid() {
        OrderId id = OrderId.generate();
        Money total = Money.of(new BigDecimal("25.50"), "EUR");
        LocalDateTime createdAt = LocalDateTime.of(2026, 1, 15, 10, 30);
        List<OrderItem> items = List.of(item("product-1", 2, "10.00", "EUR"));

        Order order = Order.reconstitute(id, "customer-1", OrderStatus.PAID, total, createdAt, items);

        assertEquals(id, order.getId());
        assertEquals("customer-1", order.getCustomerId());
        assertEquals(OrderStatus.PAID, order.getStatus());
        assertEquals(createdAt, order.getCreatedAt());
        assertEquals(0, order.getTotal().amount().compareTo(new BigDecimal("25.50")));
        assertEquals("EUR", order.getTotal().currency());
        assertEquals(1, order.getItems().size());
        assertEquals("product-1", order.getItems().getFirst().getProductId());
    }

    @Test
    void should_copy_items_list_when_reconstituting() {
        List<OrderItem> originalItems = new ArrayList<>();
        originalItems.add(item("product-1", 1, "10.00", "EUR"));

        Order order = Order.reconstitute(OrderId.generate(), "customer-1", OrderStatus.PENDING,
                null, LocalDateTime.now(), originalItems);
        originalItems.clear();

        assertEquals(1, order.getItems().size());
    }

    @Test
    void should_add_item_when_order_is_pending() {
        Order order = Order.create("customer-1");
        OrderItem item = item("product-1", 2, "10.00", "EUR");

        order.addItem(item);

        assertEquals(1, order.getItems().size());
        assertSame(item, order.getItems().getFirst());
    }

    @Test
    void should_throw_null_pointer_exception_when_item_is_null() {
        Order order = Order.create("customer-1");

        assertThrows(NullPointerException.class, () -> order.addItem(null));
    }

    @Test
    void should_throw_order_domain_exception_when_adding_item_to_paid_order() {
        Order order = Order.reconstitute(OrderId.generate(), "customer-1", OrderStatus.PAID,
                Money.of(new BigDecimal("10.00"), "EUR"), LocalDateTime.now(), List.of());

        assertThrows(OrderDomainException.class,
                () -> order.addItem(item("product-2", 1, "5.00", "EUR")));
    }

    @Test
    void should_throw_order_domain_exception_when_adding_item_to_cancelled_order() {
        Order order = Order.reconstitute(OrderId.generate(), "customer-1", OrderStatus.CANCELLED,
                null, LocalDateTime.now(), List.of());

        assertThrows(OrderDomainException.class,
                () -> order.addItem(item("product-2", 1, "5.00", "EUR")));
    }

    @Test
    void should_calculate_total_when_order_has_one_item() {
        Order order = Order.create("customer-1");
        order.addItem(item("product-1", 2, "15.50", "EUR"));

        order.calculateTotal();

        assertNotNull(order.getTotal());
        assertEquals(0, order.getTotal().amount().compareTo(new BigDecimal("31.00")));
        assertEquals("EUR", order.getTotal().currency());
    }

    @Test
    void should_calculate_total_when_order_has_multiple_items() {
        Order order = Order.create("customer-1");
        order.addItem(item("product-1", 2, "10.00", "EUR"));
        order.addItem(item("product-2", 3, "5.25", "EUR"));
        order.addItem(item("product-3", 1, "0.99", "EUR"));

        order.calculateTotal();

        assertEquals(0, order.getTotal().amount().compareTo(new BigDecimal("36.74")));
    }

    @Test
    void should_throw_empty_order_exception_when_order_has_no_items() {
        Order order = Order.create("customer-1");

        assertThrows(EmptyOrderException.class, order::calculateTotal);
    }

    @Test
    void should_throw_order_domain_exception_when_total_is_zero() {
        Order order = Order.create("customer-1");
        order.addItem(item("product-1", 2, "0.00", "EUR"));

        assertThrows(OrderDomainException.class, order::calculateTotal);
    }

    @Test
    void should_throw_illegal_argument_exception_when_items_have_different_currencies() {
        Order order = Order.create("customer-1");
        order.addItem(item("product-1", 1, "10.00", "EUR"));
        order.addItem(item("product-2", 1, "5.00", "USD"));

        assertThrows(IllegalArgumentException.class, order::calculateTotal);
    }

    @Test
    void should_pay_order_when_order_is_pending_and_has_items() {
        Order order = Order.create("customer-1");
        order.addItem(item("product-1", 2, "12.50", "EUR"));

        order.pay();

        assertEquals(OrderStatus.PAID, order.getStatus());
    }

    @Test
    void should_calculate_total_when_paying_order() {
        Order order = Order.create("customer-1");
        order.addItem(item("product-1", 3, "4.00", "EUR"));

        order.pay();

        assertNotNull(order.getTotal());
        assertEquals(0, order.getTotal().amount().compareTo(new BigDecimal("12.00")));
    }

    @Test
    void should_throw_empty_order_exception_when_paying_order_without_items() {
        Order order = Order.create("customer-1");

        assertThrows(EmptyOrderException.class, order::pay);
    }

    @Test
    void should_throw_order_already_paid_exception_when_paying_paid_order() {
        Order order = Order.reconstitute(OrderId.generate(), "customer-1", OrderStatus.PAID,
                Money.of(new BigDecimal("10.00"), "EUR"), LocalDateTime.now(), List.of());

        assertThrows(OrderAlreadyPaidException.class, order::pay);
    }

    @Test
    void should_throw_order_domain_exception_when_paying_cancelled_order() {
        Order order = Order.create("customer-1");
        order.cancel();

        assertThrows(OrderDomainException.class, order::pay);
    }

    @Test
    void should_cancel_order_when_order_is_pending() {
        Order order = Order.create("customer-1");

        order.cancel();

        assertEquals(OrderStatus.CANCELLED, order.getStatus());
    }

    @Test
    void should_throw_order_already_cancelled_exception_when_cancelling_cancelled_order() {
        Order order = Order.create("customer-1");
        order.cancel();

        assertThrows(OrderAlreadyCancelledException.class, order::cancel);
    }

    @Test
    void should_throw_order_already_cancelled_exception_when_cancelling_paid_order() {
        Order order = Order.reconstitute(OrderId.generate(), "customer-1", OrderStatus.PAID,
                Money.of(new BigDecimal("10.00"), "EUR"), LocalDateTime.now(), List.of());

        assertThrows(OrderAlreadyCancelledException.class, order::cancel);
    }

    private static OrderItem item(String productId, int quantity, String unitPrice, String currency) {
        return new OrderItem(productId, "Product " + productId, quantity,
                Money.of(new BigDecimal(unitPrice), currency));
    }
}
