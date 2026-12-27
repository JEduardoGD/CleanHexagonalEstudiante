package com.mfpe.adapter.out.notification;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import com.mfpe.model.enums.OrderStatus;
import com.mfpe.port.out.NotificationService;

import jakarta.annotation.PostConstruct;

@Component
public class SimulatedNotificationService implements NotificationService {
	
	private static final Logger log = LoggerFactory.getLogger(SimulatedNotificationService.class);
	
	@PostConstruct
	private void init() {
		log.info("init"); 
	}

	@Override
	public void notificate(String orderId, OrderStatus orderStatus) {
        log.info("[NOTIFICATION-SIMULATED] Change statuson OrderId {}: as been {}", orderId, orderStatus.getStatusStr());
	}

}
