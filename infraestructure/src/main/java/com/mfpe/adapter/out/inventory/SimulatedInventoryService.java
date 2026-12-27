package com.mfpe.adapter.out.inventory;

import com.mfpe.port.out.InventoryService;

import jakarta.annotation.PostConstruct;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class SimulatedInventoryService implements InventoryService {

    private static final Logger log = LoggerFactory.getLogger(SimulatedInventoryService.class);
    
    @PostConstruct
    private void init() {
    	log.info("[NOTIFICATION-SIMULATED] init");
    }

    @Override
    public boolean isAvailable(String productId, int quantity) {
        log.info("[NOTIFICATION-SIMULATED] Checking availability for product {} and quantity {}", productId, quantity);
        return true;
    }

}