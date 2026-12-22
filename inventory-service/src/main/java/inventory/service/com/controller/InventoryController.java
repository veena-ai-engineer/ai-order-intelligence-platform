package inventory.service.com.controller;

import inventory.service.com.dto.InventoryResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import service.InventoryService;


@RestController
@RequiredArgsConstructor
public class InventoryController {

    private InventoryService inventoryService;

    @PostMapping("/{productId}/reserve")
    public ResponseEntity<InventoryResponse> reserveStock(
            @PathVariable String productId,
            @RequestParam int quantity) {

        return ResponseEntity.ok(
                inventoryService.reserveStock(productId, quantity)
        );
    }
}
