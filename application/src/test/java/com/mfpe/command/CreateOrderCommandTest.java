package com.mfpe.command;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CreateOrderCommandTest {

    @Test
    void should_create_command_when_customer_id_is_valid() {
        // Arrange
        String customerId = "customer-1";

        // Act
        CreateOrderCommand command = new CreateOrderCommand(customerId);

        // Assert
        assertEquals(customerId, command.customerId());
    }

    @Test
    void should_throw_illegal_argument_exception_when_customer_id_is_null() {
        // Arrange
        String customerId = null;

        // Act
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> new CreateOrderCommand(customerId));

        // Assert
        assertEquals("customerId must not be null or blank", exception.getMessage());
    }

    @Test
    void should_throw_illegal_argument_exception_when_customer_id_is_blank() {
        // Arrange
        String customerId = "   ";

        // Act
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> new CreateOrderCommand(customerId));

        // Assert
        assertEquals("customerId must not be null or blank", exception.getMessage());
    }
}
