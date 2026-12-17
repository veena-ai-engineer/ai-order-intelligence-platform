package order.service.com.service;

import order.service.com.dto.OrderRequest;
import order.service.com.dto.OrderResponse;

import java.util.List;
import java.util.Optional;

public interface OrderService {
    OrderResponse createOrder(OrderRequest request);
    Optional<OrderResponse> findByID(Long orderId);
    List<OrderResponse> findAll();
    OrderResponse cancelOrder(Long orderId);
}
