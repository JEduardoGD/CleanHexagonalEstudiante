package com.mfpe.service;

import com.mfpe.exception.OrderAlreadyCancelledException;
import com.mfpe.exception.OrderNotFoundException;
import com.mfpe.model.entity.Order;
import com.mfpe.model.entity.OrderItem;
import com.mfpe.model.enums.OrderStatus;
import com.mfpe.model.vo.Money;
import com.mfpe.model.vo.OrderId;
import com.mfpe.port.out.FindOrderByIdPort;
import com.mfpe.port.out.NotificationService;
import com.mfpe.port.out.SaveOrderPort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CancelOrderServiceTest {

    @Mock
    private FindOrderByIdPort findOrderByIdPort;

    @Mock
    private SaveOrderPort saveOrderPort;

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private CancelOrderService cancelOrderService;

    @Test
    void should_cancel_and_save_order_when_order_exists() {
        // Arrange
        Order order = Order.create("customer-1");
        when(findOrderByIdPort.findById(order.getId())).thenReturn(Optional.of(order));

        // Act
        cancelOrderService.cancelOrder(order.getId().toString());

        // Assert
        assertEquals(OrderStatus.CANCELLED, order.getStatus());
        verify(findOrderByIdPort).findById(order.getId());
        verify(saveOrderPort).save(order);
        verify(notificationService).notificate(order.getId().toString(), OrderStatus.CANCELLED);
    }

    @Test
    void should_throw_order_not_found_exception_when_order_does_not_exist() {
        // Arrange
        String orderId = OrderId.generate().toString();
        when(findOrderByIdPort.findById(OrderId.of(orderId))).thenReturn(Optional.empty());

        // Act
        assertThrows(OrderNotFoundException.class, () -> cancelOrderService.cancelOrder(orderId));

        // Assert
        verifyNoInteractions(saveOrderPort);
    }

    @Test
    void should_throw_order_already_cancelled_exception_when_order_is_already_cancelled() {
        // Arrange
        Order order = Order.create("customer-1");
        order.cancel();
        when(findOrderByIdPort.findById(order.getId())).thenReturn(Optional.of(order));

        // Act
        assertThrows(OrderAlreadyCancelledException.class,
                () -> cancelOrderService.cancelOrder(order.getId().toString()));

        // Assert
        verify(saveOrderPort, never()).save(any(Order.class));
    }

    @Test
    void should_throw_order_already_cancelled_exception_when_order_is_paid() {
        // Arrange
        Order order = Order.create("customer-1");
        order.addItem(new OrderItem("product-1", "Keyboard", 1,
                Money.of(new BigDecimal("10.00"), "EUR")));
        order.pay();
        when(findOrderByIdPort.findById(order.getId())).thenReturn(Optional.of(order));

        // Act
        assertThrows(OrderAlreadyCancelledException.class,
                () -> cancelOrderService.cancelOrder(order.getId().toString()));

        // Assert
        assertEquals(OrderStatus.PAID, order.getStatus());
        verify(saveOrderPort, never()).save(any(Order.class));
    }
}
