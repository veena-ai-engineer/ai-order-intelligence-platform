package order.service.com.service;

import order.service.com.dto.OrderRequest;
import order.service.com.dto.OrderResponse;
import order.service.com.entity.Order;
import order.service.com.enums.OrderStatus;
import order.service.com.repository.OrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceImplTest {

    @Mock
    private OrderRepository orderRepository;
    @InjectMocks
    private OrderServiceImpl orderService;
    private OrderRequest request;

    @BeforeEach
    void setUp() {
        request = new OrderRequest();
        request.setCustomerId("CUST1001");
        request.setProductId("BRAKEPAD101");
        request.setQuantity(3);
        request.setUnitPrice(new BigDecimal("199.99"));
    }

    @Test
    void shouldCreateOrderSuccessfully() {

        when(orderRepository.save(any(Order.class)))
                .thenAnswer(invocation -> {
                    Order order = invocation.getArgument(0);
                    order.setId(1L);
                    return order;
                });

        var response = orderService.createOrder(request);

        assertEquals(
                new BigDecimal("599.97"),
                response.getTotalAmount()
        );

        assertEquals(OrderStatus.CREATED, response.getStatus());

        assertEquals("CUST1001", response.getCustomerId());

        verify(orderRepository, times(1)).save(any(Order.class));
    }

    @Test
    void shouldCancelOrderSuccessfully() {

        Order order = Order.builder()
                .id(101L)
                .customerId("CUST1001")
                .productId("BRAKEPAD101")
                .quantity(2)
                .unitPrice(new BigDecimal("500"))
                .totalAmount(new BigDecimal("1000"))
                .status(OrderStatus.CREATED)
                .build();

        when(orderRepository.findById(101L)).thenReturn(Optional.of(order));
        when(orderRepository.save(any(Order.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        OrderResponse response = orderService.cancelOrder(101L);
        assertEquals(OrderStatus.CANCELLED, response.getStatus());
        verify(orderRepository).save(order);
    }

}