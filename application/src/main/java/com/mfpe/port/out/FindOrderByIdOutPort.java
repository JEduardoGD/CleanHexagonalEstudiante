package com.mfpe.port.out;

import java.util.Optional;

import com.mfpe.model.entity.Order;
import com.mfpe.model.vo.OrderId;

public interface FindOrderByIdOutPort {
	Optional<Order> findById(OrderId orderId);
}
