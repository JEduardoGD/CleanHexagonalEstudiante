package com.mfpe.port.in;

import com.mfpe.command.CreateOrderCommand;
import com.mfpe.model.entity.Order;
import com.mfpe.model.entity.OrderItem;
import com.mfpe.model.vo.OrderId;

/*
 * Interfaz que define el caso de uso para crear una nueva orden.
 */
public interface CreateOrderUseCase {
	Order createOrder(CreateOrderCommand command);
}