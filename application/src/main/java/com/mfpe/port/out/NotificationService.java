package com.mfpe.port.out;

import com.mfpe.model.enums.OrderStatus;

public interface NotificationService {
	void notificate(String orderId, OrderStatus orderStatus);
}
