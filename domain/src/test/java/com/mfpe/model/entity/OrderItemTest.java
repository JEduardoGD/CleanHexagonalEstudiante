package com.mfpe.model.entity;

import com.mfpe.exception.OrderDomainException;
import com.mfpe.model.vo.Money;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class OrderItemTest {

    @Test
    void should_create_item_when_arguments_are_valid() {
        Money unitPrice = Money.of(new BigDecimal("19.99"), "EUR");

        OrderItem item = new OrderItem("product-1", "Mechanical Keyboard", 2, unitPrice);

        assertEquals("product-1", item.getProductId());
        assertEquals("Mechanical Keyboard", item.getProductName());
        assertEquals(2, item.getQuantity());
        assertEquals(unitPrice, item.getUnitPrice());
    }

    @Test
    void should_throw_null_pointer_exception_when_product_id_is_null() {
        Money unitPrice = Money.of(new BigDecimal("10.00"), "EUR");

        assertThrows(NullPointerException.class,
                () -> new OrderItem(null, "Keyboard", 1, unitPrice));
    }

    @Test
    void should_throw_null_pointer_exception_when_product_name_is_null() {
        Money unitPrice = Money.of(new BigDecimal("10.00"), "EUR");

        assertThrows(NullPointerException.class,
                () -> new OrderItem("product-1", null, 1, unitPrice));
    }

    @Test
    void should_throw_null_pointer_exception_when_unit_price_is_null() {
        assertThrows(NullPointerException.class,
                () -> new OrderItem("product-1", "Keyboard", 1, null));
    }

    @Test
    void should_throw_order_domain_exception_when_product_id_is_blank() {
        Money unitPrice = Money.of(new BigDecimal("10.00"), "EUR");

        assertThrows(OrderDomainException.class,
                () -> new OrderItem("   ", "Keyboard", 1, unitPrice));
    }

    @Test
    void should_throw_order_domain_exception_when_quantity_is_zero() {
        Money unitPrice = Money.of(new BigDecimal("10.00"), "EUR");

        assertThrows(OrderDomainException.class,
                () -> new OrderItem("product-1", "Keyboard", 0, unitPrice));
    }

    @Test
    void should_throw_order_domain_exception_when_quantity_is_negative() {
        Money unitPrice = Money.of(new BigDecimal("10.00"), "EUR");

        assertThrows(OrderDomainException.class,
                () -> new OrderItem("product-1", "Keyboard", -3, unitPrice));
    }

    @Test
    void should_calculate_subtotal_when_quantity_is_one() {
        OrderItem item = new OrderItem("product-1", "Keyboard", 1,
                Money.of(new BigDecimal("19.99"), "EUR"));

        Money subtotal = item.calculateSubtotal();

        assertEquals(0, subtotal.amount().compareTo(new BigDecimal("19.99")));
        assertEquals("EUR", subtotal.currency());
    }

    @Test
    void should_calculate_subtotal_when_quantity_is_greater_than_one() {
        OrderItem item = new OrderItem("product-1", "Keyboard", 3,
                Money.of(new BigDecimal("12.50"), "EUR"));

        Money subtotal = item.calculateSubtotal();

        assertEquals(0, subtotal.amount().compareTo(new BigDecimal("37.50")));
    }

    @Test
    void should_calculate_zero_subtotal_when_unit_price_is_zero() {
        OrderItem item = new OrderItem("product-1", "Keyboard", 4,
                Money.of(BigDecimal.ZERO, "EUR"));

        Money subtotal = item.calculateSubtotal();

        assertEquals(0, subtotal.amount().compareTo(BigDecimal.ZERO));
    }
}
