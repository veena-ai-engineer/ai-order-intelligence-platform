package inventory.service.com.service;

import inventory.service.com.dto.InventoryResponse;

public interface InventoryService {
    InventoryResponse addInventory(InventoryResponse request);
    InventoryResponse getInventory(String productId);
    InventoryResponse reserveStock(String productId, int quantity);
}
