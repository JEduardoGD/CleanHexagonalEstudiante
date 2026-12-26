package com.mfpe.adapter.out.jpa;

import com.mfpe.adapter.out.jpa.entity.OrderJpaEntity;
import com.mfpe.model.entity.Order;
import com.mfpe.model.enums.OrderStatus;
import com.mfpe.model.vo.OrderId;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderRepositoryAdapterTest {

    private static final String ORDER_ID = "00000000-0000-0000-0000-000000000001";

    @Mock
    private SpringDataOrderRepository springRepository;

    @Mock
    private OrderMapper mapper;

    @InjectMocks
    private OrderRepositoryAdapter adapter;

    @Test
    void save_shouldDelegateToSpringRepositoryWithMappedEntity() {
        // Arrange
        Order order = createOrder();
        OrderJpaEntity entity = new OrderJpaEntity();
        when(mapper.toJpa(order)).thenReturn(entity);
        when(springRepository.save(entity)).thenReturn(entity);
        when(mapper.toDomain(entity)).thenReturn(order);

        // Act
        adapter.save(order);

        // Assert
        verify(mapper).toJpa(order);
        verify(springRepository).save(entity);
    }

    @Test
    void save_shouldReturnDomainOrderMappedFromSavedEntity() {
        // Arrange
        Order order = createOrder();
        OrderJpaEntity entity = new OrderJpaEntity();
        OrderJpaEntity savedEntity = new OrderJpaEntity();
        Order savedOrder = createOrder();
        when(mapper.toJpa(order)).thenReturn(entity);
        when(springRepository.save(entity)).thenReturn(savedEntity);
        when(mapper.toDomain(savedEntity)).thenReturn(savedOrder);

        // Act
        Order result = adapter.save(order);

        // Assert
        assertSame(savedOrder, result);
        verify(mapper).toDomain(savedEntity);
    }

    @Test
    void findById_shouldReturnMappedOrder_whenFound() {
        // Arrange
        OrderId orderId = OrderId.of(ORDER_ID);
        OrderJpaEntity entity = new OrderJpaEntity();
        Order order = createOrder();
        when(springRepository.findById(orderId.toString())).thenReturn(Optional.of(entity));
        when(mapper.toDomain(entity)).thenReturn(order);

        // Act
        Optional<Order> result = adapter.findById(orderId);

        // Assert
        assertTrue(result.isPresent());
        assertSame(order, result.get());
        verify(springRepository).findById(orderId.toString());
        verify(mapper).toDomain(entity);
    }

    @Test
    void findById_shouldReturnEmpty_whenNotFound() {
        // Arrange
        OrderId orderId = OrderId.of(ORDER_ID);
        when(springRepository.findById(orderId.toString())).thenReturn(Optional.empty());

        // Act
        Optional<Order> result = adapter.findById(orderId);

        // Assert
        assertTrue(result.isEmpty());
        verifyNoInteractions(mapper);
    }

    private Order createOrder() {
        return Order.reconstitute(
                OrderId.of(ORDER_ID),
                "customer-1",
                OrderStatus.PENDING,
                null,
                LocalDateTime.of(2026, 1, 15, 10, 30),
                List.of()
        );
    }
}
