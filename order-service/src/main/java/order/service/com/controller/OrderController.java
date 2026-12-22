package order.service.com.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import order.service.com.dto.OrderRequest;
import order.service.com.dto.OrderResponse;
import order.service.com.service.OrderService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(@Valid @RequestBody OrderRequest request){
        OrderResponse orderResponse = orderService.createOrder(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(orderResponse);

    }
    @GetMapping("/{id}")
    public ResponseEntity<OrderResponse> findByID(@PathVariable("id") Long orderId){
       return   orderService.findByID(orderId).map(ResponseEntity::ok)
               .orElseGet(()-> ResponseEntity.notFound().build());
    }
    @GetMapping
    public ResponseEntity<List<OrderResponse>> findAll() {
        return ResponseEntity.ok(orderService.findAll());
    }

    @PatchMapping("/{id}/cancel")
    public OrderResponse cancelOrder(@PathVariable("id") Long orderId) {
        return orderService.cancelOrder(orderId);

    }

}
