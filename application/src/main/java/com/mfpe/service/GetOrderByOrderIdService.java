package com.mfpe.service;

import com.mfpe.model.entity.Order;
import com.mfpe.model.vo.OrderId;
import com.mfpe.port.in.GetOrderByOrderIdUseCase;
import com.mfpe.port.out.FindOrderByIdPort;

public class GetOrderByOrderIdService implements GetOrderByOrderIdUseCase {
	
	private final FindOrderByIdPort findOrderByIdPort;

    public GetOrderByOrderIdService(FindOrderByIdPort findOrderByIdPort) {
        this.findOrderByIdPort = findOrderByIdPort;
    }

	
	/**
	 * Devuelve un objeto Order a partir de su objeto OrderId
	 */
	@Override
	public Order getOrderByOrderId(OrderId orderId) {
 		return null;
	}
}
