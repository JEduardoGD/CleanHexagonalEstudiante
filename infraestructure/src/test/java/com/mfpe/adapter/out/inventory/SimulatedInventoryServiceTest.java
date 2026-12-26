package com.mfpe.adapter.out.inventory;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class SimulatedInventoryServiceTest {

    private final SimulatedInventoryService inventoryService = new SimulatedInventoryService();

    @Test
    void isAvailable_shouldReturnTrue() {
        // Arrange
        String productId = "product-1";
        int quantity = 5;

        // Act
        boolean result = inventoryService.isAvailable(productId, quantity);

        // Assert
        assertTrue(result);
    }
}
