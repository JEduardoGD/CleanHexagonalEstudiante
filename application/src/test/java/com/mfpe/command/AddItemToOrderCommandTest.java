package com.mfpe.command;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AddItemToOrderCommandTest {

    @Test
    void should_create_command_when_all_arguments_are_valid() {
        // Arrange
        BigDecimal unitPrice = new BigDecimal("19.99");

        // Act
        AddItemToOrderCommand command = new AddItemToOrderCommand(
                "order-1", "product-1", "Keyboard", 2, unitPrice, "EUR");

        // Assert
        assertEquals("order-1", command.orderId());
        assertEquals("product-1", command.productId());
        assertEquals("Keyboard", command.productName());
        assertEquals(2, command.quantity());
        assertEquals(0, command.unitPrice().compareTo(unitPrice));
        assertEquals("EUR", command.currency());
    }

    @Test
    void should_throw_illegal_argument_exception_when_order_id_is_null() {
        // Arrange
        BigDecimal unitPrice = new BigDecimal("19.99");

        // Act
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> new AddItemToOrderCommand(null, "product-1", "Keyboard", 2, unitPrice, "EUR"));

        // Assert
        assertEquals("orderId must not be null or blank", exception.getMessage());
    }

    @Test
    void should_throw_illegal_argument_exception_when_order_id_is_blank() {
        // Arrange
        BigDecimal unitPrice = new BigDecimal("19.99");

        // Act
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> new AddItemToOrderCommand("   ", "product-1", "Keyboard", 2, unitPrice, "EUR"));

        // Assert
        assertEquals("orderId must not be null or blank", exception.getMessage());
    }

    @Test
    void should_throw_illegal_argument_exception_when_product_id_is_null() {
        // Arrange
        BigDecimal unitPrice = new BigDecimal("19.99");

        // Act
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> new AddItemToOrderCommand("order-1", null, "Keyboard", 2, unitPrice, "EUR"));

        // Assert
        assertEquals("productId must not be null or blank", exception.getMessage());
    }

    @Test
    void should_throw_illegal_argument_exception_when_product_id_is_blank() {
        // Arrange
        BigDecimal unitPrice = new BigDecimal("19.99");

        // Act
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> new AddItemToOrderCommand("order-1", "   ", "Keyboard", 2, unitPrice, "EUR"));

        // Assert
        assertEquals("productId must not be null or blank", exception.getMessage());
    }

    @Test
    void should_throw_illegal_argument_exception_when_quantity_is_zero() {
        // Arrange
        BigDecimal unitPrice = new BigDecimal("19.99");

        // Act
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> new AddItemToOrderCommand("order-1", "product-1", "Keyboard", 0, unitPrice, "EUR"));

        // Assert
        assertEquals("quantity must be a positive integer", exception.getMessage());
    }

    @Test
    void should_throw_illegal_argument_exception_when_quantity_is_negative() {
        // Arrange
        BigDecimal unitPrice = new BigDecimal("19.99");

        // Act
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> new AddItemToOrderCommand("order-1", "product-1", "Keyboard", -1, unitPrice, "EUR"));

        // Assert
        assertEquals("quantity must be a positive integer", exception.getMessage());
    }
}
