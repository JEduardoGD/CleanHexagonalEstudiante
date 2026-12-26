package com.mfpe.adapter.out.payment;

import com.mfpe.model.vo.Money;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertTrue;

class SimulatedPaymentGatewayTest {

    private final SimulatedPaymentGateway gateway = new SimulatedPaymentGateway();

    @Test
    void processPayment_shouldReturnTrue() {
        // Arrange
        String orderId = "order-1";
        Money amount = Money.of(new BigDecimal("100.00"), "EUR");

        // Act
        boolean result = gateway.processPayment(orderId, amount);

        // Assert
        assertTrue(result);
    }
}
