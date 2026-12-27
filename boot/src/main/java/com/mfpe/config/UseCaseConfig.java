package com.mfpe.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.mfpe.port.in.AddItemToOrderUseCase;
import com.mfpe.port.in.CancelOrderUseCase;
import com.mfpe.port.in.CreateOrderUseCase;
import com.mfpe.port.in.GetOrderByIdUseCase;
import com.mfpe.port.in.PayOrderUseCase;
import com.mfpe.port.out.FindOrderByIdOutPort;
import com.mfpe.port.out.FindOrderByIdPort;
import com.mfpe.port.out.InventoryService;
import com.mfpe.port.out.NotificationService;
import com.mfpe.port.out.PaymentGateway;
import com.mfpe.port.out.SaveOrderPort;
import com.mfpe.service.AddItemToOrderService;
import com.mfpe.service.CancelOrderService;
import com.mfpe.service.CreateOrderService;
import com.mfpe.service.GetOrderByIdService;
import com.mfpe.service.PayOrderService;

@Configuration
public class UseCaseConfig {

    @Bean
    public CreateOrderUseCase createOrderUseCase(SaveOrderPort port) {
        return new CreateOrderService(port);
    }

    @Bean
    public AddItemToOrderUseCase addItemToOrderUseCase(
            FindOrderByIdPort findOrderByIdPort,
            SaveOrderPort saveOrderPort,
            InventoryService inventoryService
    ) {
        return new AddItemToOrderService(findOrderByIdPort, inventoryService, saveOrderPort);
    }

    @Bean
    public PayOrderUseCase payOrderUseCase(
            FindOrderByIdPort findOrderByIdPort,
            SaveOrderPort saveOrderPort,
            PaymentGateway paymentGateway,
            NotificationService notificationService
    ) {
        return new PayOrderService(findOrderByIdPort, paymentGateway, saveOrderPort, notificationService);
    }

    @Bean
    public CancelOrderUseCase cancelOrderUseCase(
            FindOrderByIdPort findOrderByIdPort,
            SaveOrderPort saveOrderPort,
            NotificationService notificationService
    ) {
        return new CancelOrderService(findOrderByIdPort, saveOrderPort, notificationService);
    }
    
    @Bean
    public GetOrderByIdUseCase getOrderByIdUseCase(
    		FindOrderByIdOutPort findOrderByIdOutPort) {
    	return new GetOrderByIdService(findOrderByIdOutPort);
    }


}
