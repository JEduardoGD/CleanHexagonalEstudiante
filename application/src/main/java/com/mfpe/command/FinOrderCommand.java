package com.mfpe.command;

public record FinOrderCommand(String orderId) {
	public FinOrderCommand {
		if (orderId == null || orderId.isBlank()) {
			throw new IllegalArgumentException("customerId must not be null or blank");
		}

	}
}
