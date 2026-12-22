package order.service.com.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import order.service.com.dto.OrderRequest;
import order.service.com.dto.OrderResponse;
import order.service.com.entity.Order;
import order.service.com.enums.OrderStatus;
import order.service.com.repository.OrderRepository;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {
    private final OrderRepository orderRepository;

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
