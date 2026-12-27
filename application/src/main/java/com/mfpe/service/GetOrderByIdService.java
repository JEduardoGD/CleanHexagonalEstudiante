package com.mfpe.service;

import com.mfpe.command.FinOrderCommand;
import com.mfpe.exception.OrderNotFoundException;
import com.mfpe.model.entity.Order;
import com.mfpe.model.vo.OrderId;
import com.mfpe.port.in.GetOrderByIdUseCase;
import com.mfpe.port.out.FindOrderByIdOutPort;

public class GetOrderByIdService implements GetOrderByIdUseCase {
	
	private final FindOrderByIdOutPort findOrderByIdOutPort;

	public GetOrderByIdService(FindOrderByIdOutPort findOrderByIdOutPort) {
		this.findOrderByIdOutPort = findOrderByIdOutPort;
	}

	/**
	 * Devuelve un objeto Order a partir de su id
	 */
	@Override
	public Order getOrderById(FinOrderCommand finOrderCommand) {
        return findOrderByIdOutPort.findById(OrderId.of(finOrderCommand.orderId()))
                .orElseThrow(() -> new OrderNotFoundException(finOrderCommand.orderId()));
	}

}
