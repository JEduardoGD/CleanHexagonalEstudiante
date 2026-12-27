package com.mfpe.port.in;

import com.mfpe.command.FinOrderCommand;
import com.mfpe.model.entity.Order;

public interface GetOrderByIdUseCase {
	Order getOrderById(FinOrderCommand finOrderCommand);
}
