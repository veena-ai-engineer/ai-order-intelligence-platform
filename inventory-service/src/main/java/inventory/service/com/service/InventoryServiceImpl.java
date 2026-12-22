package inventory.service.com.service;

import inventory.service.com.dto.InventoryResponse;
import inventory.service.com.entity.Inventory;
import inventory.service.com.repository.InventoryRepository;
import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class InventoryServiceImpl implements InventoryService{

    private InventoryRepository inventoryRepository;

    @Override
    @Transactional
    public InventoryResponse addInventory(InventoryResponse request) {
        if(inventoryRepository.findByProductId(request.getProductId()).isPresent()){
            throw new ResponseStatusException(HttpStatus.CONFLICT,"\"Inventory already exists for this product");
        }

        Inventory inventory = Inventory.builder().productId(request.getProductId())
                .availableQuantity(request.getAvailableQuantity()).build();
        Inventory  savedInventory =  inventoryRepository.save(inventory);
        return mapToResponse(savedInventory);
    }

    @Override
    @Transactional
    public InventoryResponse getInventory(String productId) {
        Inventory inventory = inventoryRepository.findByProductId(productId).orElseThrow(()->new
                ResponseStatusException(HttpStatus.NOT_FOUND,"Product inventory not found"));
        return  mapToResponse(inventory);
    }

    @Override
    @Transactional
    public InventoryResponse reserveStock(String productId, int quantity) {
        if (quantity <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Quantity must be greater than zero"
            );
        }

        int updatedRows = inventoryRepository.reserveStock(
                productId, quantity
        );

        if (updatedRows == 0) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Insufficient stock or product not found"
            );
        }
        Inventory inventory = inventoryRepository
                .findByProductId(productId)
                .orElseThrow();

        return mapToResponse(inventory);
    }

    private InventoryResponse mapToResponse(Inventory inventory) {

        return InventoryResponse.builder()
                .id(inventory.getId())
                .productId(inventory.getProductId())
                .availableQuantity(inventory.getAvailableQuantity())
                .build();
    }

}

