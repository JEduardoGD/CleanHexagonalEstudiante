package com.mfpe.service;

import com.mfpe.command.AddItemToOrderCommand;
import com.mfpe.exception.OrderDomainException;
import com.mfpe.exception.OrderNotFoundException;
import com.mfpe.model.entity.Order;
import com.mfpe.model.entity.OrderItem;
import com.mfpe.model.enums.OrderStatus;
import com.mfpe.model.vo.Money;
import com.mfpe.model.vo.OrderId;
import com.mfpe.port.out.FindOrderByIdPort;
import com.mfpe.port.out.InventoryService;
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
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AddItemToOrderServiceTest {

    @Mock
    private FindOrderByIdPort findOrderByIdPort;

    @Mock
    private InventoryService inventoryService;

    @Mock
    private SaveOrderPort saveOrderPort;

    @InjectMocks
    private AddItemToOrderService addItemToOrderService;

    @Test
    void should_save_order_with_new_item_when_inventory_is_available() {
        // Arrange
        Order order = Order.create("customer-1");
        AddItemToOrderCommand command = commandFor(order, "product-1", "Keyboard", 2, "10.00", "EUR");
        when(findOrderByIdPort.findById(order.getId())).thenReturn(Optional.of(order));
        when(inventoryService.isAvailable("product-1", 2)).thenReturn(true);
        when(saveOrderPort.save(order)).thenReturn(order);

        // Act
        Order result = addItemToOrderService.addItem(command);

        // Assert
        assertEquals(1, result.getItems().size());
        OrderItem item = result.getItems().getFirst();
        assertEquals("product-1", item.getProductId());
        assertEquals("Keyboard", item.getProductName());
        assertEquals(2, item.getQuantity());
        assertEquals(0, item.getUnitPrice().amount().compareTo(new BigDecimal("10.00")));
        assertEquals("EUR", item.getUnitPrice().currency());
        assertEquals(0, result.getTotal().amount().compareTo(new BigDecimal("20.00")));
        assertEquals(OrderStatus.PENDING, result.getStatus());
        verify(findOrderByIdPort).findById(order.getId());
        verify(inventoryService).isAvailable("product-1", 2);
        verify(saveOrderPort).save(order);
    }

    @Test
    void should_recalculate_total_when_order_already_has_items() {
        // Arrange
        Order order = Order.create("customer-1");
        order.addItem(new OrderItem("product-1", "Mouse", 1,
                Money.of(new BigDecimal("5.00"), "EUR")));
        AddItemToOrderCommand command = commandFor(order, "product-2", "Keyboard", 2, "10.00", "EUR");
        when(findOrderByIdPort.findById(order.getId())).thenReturn(Optional.of(order));
        when(inventoryService.isAvailable("product-2", 2)).thenReturn(true);
        when(saveOrderPort.save(order)).thenReturn(order);

        // Act
        Order result = addItemToOrderService.addItem(command);

        // Assert
        assertEquals(2, result.getItems().size());
        assertEquals(0, result.getTotal().amount().compareTo(new BigDecimal("25.00")));
        verify(saveOrderPort).save(order);
    }

    @Test
    void should_throw_order_not_found_exception_when_order_does_not_exist() {
        // Arrange
        OrderId orderId = OrderId.generate();
        AddItemToOrderCommand command = new AddItemToOrderCommand(
                orderId.toString(), "product-1", "Keyboard", 1, new BigDecimal("10.00"), "EUR");
        when(findOrderByIdPort.findById(orderId)).thenReturn(Optional.empty());

        // Act
        assertThrows(OrderNotFoundException.class, () -> addItemToOrderService.addItem(command));

        // Assert
        verifyNoInteractions(inventoryService, saveOrderPort);
    }

    @Test
    void should_throw_order_domain_exception_when_product_is_not_available() {
        // Arrange
        Order order = Order.create("customer-1");
        AddItemToOrderCommand command = commandFor(order, "product-1", "Keyboard", 3, "10.00", "EUR");
        when(findOrderByIdPort.findById(order.getId())).thenReturn(Optional.of(order));
        when(inventoryService.isAvailable("product-1", 3)).thenReturn(false);

        // Act
        OrderDomainException exception = assertThrows(OrderDomainException.class,
                () -> addItemToOrderService.addItem(command));

        // Assert
        assertTrue(exception.getMessage().contains("product-1"));
        assertTrue(order.getItems().isEmpty());
        verifyNoInteractions(saveOrderPort);
    }

    @Test
    void should_throw_order_domain_exception_when_adding_item_to_paid_order() {
        // Arrange
        Order order = Order.create("customer-1");
        order.addItem(new OrderItem("product-1", "Mouse", 1,
                Money.of(new BigDecimal("5.00"), "EUR")));
        order.pay();
        AddItemToOrderCommand command = commandFor(order, "product-2", "Keyboard", 1, "10.00", "EUR");
        when(findOrderByIdPort.findById(order.getId())).thenReturn(Optional.of(order));
        when(inventoryService.isAvailable("product-2", 1)).thenReturn(true);

        // Act
        assertThrows(OrderDomainException.class, () -> addItemToOrderService.addItem(command));

        // Assert
        assertEquals(OrderStatus.PAID, order.getStatus());
        assertEquals(1, order.getItems().size());
        verifyNoInteractions(saveOrderPort);
    }

    private static AddItemToOrderCommand commandFor(Order order, String productId, String productName,
                                                    int quantity, String unitPrice, String currency) {
        return new AddItemToOrderCommand(order.getId().toString(), productId, productName,
                quantity, new BigDecimal(unitPrice), currency);
    }
}
