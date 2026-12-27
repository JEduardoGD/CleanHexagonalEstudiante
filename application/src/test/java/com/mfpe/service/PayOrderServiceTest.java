package com.mfpe.service;

import com.mfpe.exception.EmptyOrderException;
import com.mfpe.exception.OrderDomainException;
import com.mfpe.exception.OrderNotFoundException;
import com.mfpe.model.entity.Order;
import com.mfpe.model.entity.OrderItem;
import com.mfpe.model.enums.OrderStatus;
import com.mfpe.model.vo.Money;
import com.mfpe.model.vo.OrderId;
import com.mfpe.port.out.FindOrderByIdPort;
import com.mfpe.port.out.NotificationService;
import com.mfpe.port.out.PaymentGateway;
import com.mfpe.port.out.SaveOrderPort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PayOrderServiceTest {

    @Mock
    private FindOrderByIdPort findOrderByIdPort;

    @Mock
    private PaymentGateway paymentGateway;

    @Mock
    private SaveOrderPort saveOrderPort;

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private PayOrderService payOrderService;

    @Test
    void should_pay_and_save_order_when_payment_succeeds() {
        // Arrange
        Order order = Order.create("customer-1");
        order.addItem(new OrderItem("product-1", "Keyboard", 2,
                Money.of(new BigDecimal("10.00"), "EUR")));
        when(findOrderByIdPort.findById(order.getId())).thenReturn(Optional.of(order));
        when(paymentGateway.processPayment(anyString(), any(Money.class))).thenReturn(true);

        // Act
        payOrderService.payOrder(order.getId().toString());

        // Assert
        assertEquals(OrderStatus.PAID, order.getStatus());
        assertNotNull(order.getTotal());
        assertEquals(0, order.getTotal().amount().compareTo(new BigDecimal("20.00")));
        verify(paymentGateway).processPayment(eq(order.getId().toString()),
                argThat(money -> money.amount().compareTo(new BigDecimal("20.00")) == 0
                        && "EUR".equals(money.currency())));
        verify(saveOrderPort).save(order);
        verify(notificationService).notificate(order.getId().toString(), OrderStatus.PAID);
    }

    @Test
    void should_throw_order_not_found_exception_when_order_does_not_exist() {
        // Arrange
        String orderId = OrderId.generate().toString();
        when(findOrderByIdPort.findById(OrderId.of(orderId))).thenReturn(Optional.empty());

        // Act
        assertThrows(OrderNotFoundException.class, () -> payOrderService.payOrder(orderId));

        // Assert
        verifyNoInteractions(paymentGateway, saveOrderPort);
    }

    @Test
    void should_throw_order_domain_exception_when_payment_fails() {
        // Arrange
        Order order = Order.create("customer-1");
        order.addItem(new OrderItem("product-1", "Keyboard", 1,
                Money.of(new BigDecimal("10.00"), "EUR")));
        when(findOrderByIdPort.findById(order.getId())).thenReturn(Optional.of(order));
        when(paymentGateway.processPayment(anyString(), any(Money.class))).thenReturn(false);

        // Act
        assertThrows(OrderDomainException.class,
                () -> payOrderService.payOrder(order.getId().toString()));

        // Assert
        assertEquals(OrderStatus.PENDING, order.getStatus());
        verify(saveOrderPort, never()).save(any(Order.class));
    }

    @Test
    void should_throw_empty_order_exception_when_order_has_no_items() {
        // Arrange
        Order order = Order.create("customer-1");
        when(findOrderByIdPort.findById(order.getId())).thenReturn(Optional.of(order));

        // Act
        assertThrows(EmptyOrderException.class,
                () -> payOrderService.payOrder(order.getId().toString()));

        // Assert
        verifyNoInteractions(paymentGateway, saveOrderPort);
    }
}
