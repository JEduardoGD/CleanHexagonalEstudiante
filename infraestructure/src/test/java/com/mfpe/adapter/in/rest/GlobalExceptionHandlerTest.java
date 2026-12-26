package com.mfpe.adapter.in.rest;

import com.mfpe.exception.EmptyOrderException;
import com.mfpe.exception.OrderAlreadyCancelledException;
import com.mfpe.exception.OrderAlreadyPaidException;
import com.mfpe.exception.OrderDomainException;
import com.mfpe.exception.OrderNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.LocalDateTime;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void handleNotFound_shouldReturn404AndErrorBody() {
        // Arrange
        OrderNotFoundException exception = new OrderNotFoundException("order-1");

        // Act
        ResponseEntity<Map<String, Object>> response = handler.handleNotFound(exception);

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        Map<String, Object> body = response.getBody();
        assertNotNull(body);
        assertEquals("Order with id [order-1] was not found.", body.get("error"));
        assertDoesNotThrow(() -> LocalDateTime.parse((String) body.get("timestamp")));
    }

    @Test
    void handleConflict_shouldReturn409_whenOrderAlreadyPaid() {
        // Arrange
        OrderAlreadyPaidException exception = new OrderAlreadyPaidException("order-1");

        // Act
        ResponseEntity<Map<String, Object>> response = handler.handleConflict(exception);

        // Assert
        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        Map<String, Object> body = response.getBody();
        assertNotNull(body);
        assertEquals("Order with id [order-1] has already been paid.", body.get("error"));
        assertDoesNotThrow(() -> LocalDateTime.parse((String) body.get("timestamp")));
    }

    @Test
    void handleConflict_shouldReturn409_whenOrderAlreadyCancelled() {
        // Arrange
        OrderAlreadyCancelledException exception = new OrderAlreadyCancelledException("order-1");

        // Act
        ResponseEntity<Map<String, Object>> response = handler.handleConflict(exception);

        // Assert
        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        Map<String, Object> body = response.getBody();
        assertNotNull(body);
        assertEquals("Order with id [order-1] has already been cancelled.", body.get("error"));
        assertDoesNotThrow(() -> LocalDateTime.parse((String) body.get("timestamp")));
    }

    @Test
    void handleEmpty_shouldReturn400WithFixedMessage() {
        // Arrange
        EmptyOrderException exception = new EmptyOrderException();

        // Act
        ResponseEntity<Map<String, Object>> response = handler.handleEmpty(exception);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        Map<String, Object> body = response.getBody();
        assertNotNull(body);
        assertEquals("Order cannot be empty.", body.get("error"));
        assertDoesNotThrow(() -> LocalDateTime.parse((String) body.get("timestamp")));
    }

    @Test
    void handleDomainException_shouldReturn400WithMessage() {
        // Arrange
        OrderDomainException exception = new OrderDomainException("invalid order");

        // Act
        ResponseEntity<Map<String, Object>> response = handler.handleDomainException(exception);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        Map<String, Object> body = response.getBody();
        assertNotNull(body);
        assertEquals("invalid order", body.get("error"));
        assertDoesNotThrow(() -> LocalDateTime.parse((String) body.get("timestamp")));
    }

    @Test
    void handleGeneric_shouldReturn500WithMessage() {
        // Arrange
        Exception exception = new RuntimeException("unexpected error");

        // Act
        ResponseEntity<Map<String, Object>> response = handler.handleGeneric(exception);

        // Assert
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        Map<String, Object> body = response.getBody();
        assertNotNull(body);
        assertEquals("unexpected error", body.get("error"));
        assertDoesNotThrow(() -> LocalDateTime.parse((String) body.get("timestamp")));
    }
}
