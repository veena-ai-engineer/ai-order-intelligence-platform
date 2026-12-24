package order.service.com.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import order.service.com.dto.OrderRequest;
import order.service.com.dto.OrderResponse;
import order.service.com.entity.Order;
import order.service.com.enums.OrderStatus;
import order.service.com.enums.OutboxStatusEnums;
import order.service.com.event.OrderCreatedEvent;
import order.service.com.outbox.OutboxEvent;
import order.service.com.repository.OrderRepository;

import order.service.com.repository.OutboxRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {
    private final OrderRepository orderRepository;
    private final OutboxRepository outboxRepository;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional
    public OrderResponse createOrder(OrderRequest request) {
        // Calculate total amount
        BigDecimal totalAmount = request.getUnitPrice().multiply(BigDecimal.valueOf(request.getQuantity()));

        //convert DTO into Entity
        Order order = Order.builder().customerId(request.getCustomerId())
                .productId(request.getProductId())
                .quantity(request.getQuantity())
                .unitPrice(request.getUnitPrice())
                .totalAmount(totalAmount)
                .status(OrderStatus.CREATED).build();

        Order savedOrder = orderRepository.save(order);

        UUID eventId = UUID.randomUUID();

        OrderCreatedEvent event = new OrderCreatedEvent(
                eventId.toString(),
                savedOrder.getId(),
                savedOrder.getCustomerId(),
                savedOrder.getProductId(),
                savedOrder.getQuantity(),
                savedOrder.getTotalAmount(),
                Instant.now()
        );

        String payload;

        try {
            payload = objectMapper.writeValueAsString(event);
        } catch (JacksonException ex) {
            throw new IllegalStateException(
                    "Failed to serialize ORDER_CREATED event", ex
            );
        }

        OutboxEvent outboxEvent = OutboxEvent.builder()
                .id(eventId)
                .aggregateType("ORDER")
                .aggregateId(savedOrder.getId().toString())
                .eventType("ORDER_CREATED")
                .payload(payload)
                .status(OutboxStatusEnums.PENDING)
                .createdAt(Instant.now())
                .build();

        outboxRepository.save(outboxEvent);
        return mapToResponse(savedOrder);
    }

    @Override
    @Transactional
    @Cacheable(value = "orders", key = "#orderId")
    public Optional<OrderResponse> findByID(Long orderId) {
        return orderRepository.findById(orderId).map(this::mapToResponse);
    }

    @Override
    @Transactional
    public List<OrderResponse> findAll() {
        return orderRepository.findAll().stream()
                .map(this::mapToResponse).toList();
    }

    private OrderResponse mapToResponse(Order savedOrder) {
        //convert DTO into Entity
        return OrderResponse.builder().id(savedOrder.getId())
                .customerId(savedOrder.getCustomerId())
                .quantity(savedOrder.getQuantity())
                .unitPrice(savedOrder.getUnitPrice())
                .productId(savedOrder.getProductId())
                .totalAmount(savedOrder.getTotalAmount())
                .status(savedOrder.getStatus())
                .createdAt(savedOrder.getCreatedAt())
                .updatedAt(savedOrder.getUpdatedAt())
                .build();
    }

    @Override
    @Transactional
    @CacheEvict(value = "orders", key = "#orderId")
    public OrderResponse cancelOrder(Long orderId) {
        Order order = orderRepository.findById(orderId).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found: " + orderId));
        if (order.getStatus() != OrderStatus.CREATED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Order cannot be cancelled in status: "
                            + order.getStatus());
        }
        order.setStatus(OrderStatus.CANCELLED);
       Order savedOrder =  orderRepository.save(order);
       return mapToResponse(savedOrder);

    }
}
