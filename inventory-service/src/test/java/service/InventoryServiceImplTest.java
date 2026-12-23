package service;

import inventory.service.com.dto.InventoryResponse;
import inventory.service.com.entity.Inventory;
import inventory.service.com.repository.InventoryRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InventoryServiceImplTest {


        @InjectMocks
        private inventory.service.com.service.InventoryServiceImpl inventoryService;

    @Mock
    private InventoryRepository inventoryRepository;

    @Test
    void shouldReserveStockSuccessfully() {

        Inventory inventory = Inventory.builder()
                .id(1L)
                .productId("BRAKEPAD101")
                .availableQuantity(7)
                .build();

        Mockito.when(inventoryRepository.reserveStock("BRAKEPAD101", 3))
                .thenReturn(1);

        Mockito.when(inventoryRepository.findByProductId("BRAKEPAD101"))
                .thenReturn(Optional.of(inventory));

        InventoryResponse response =
                inventoryService.reserveStock("BRAKEPAD101", 3);

        assertEquals(7, response.getAvailableQuantity());
        verify(inventoryRepository)
                .reserveStock("BRAKEPAD101", 3);
    }
    @Test
    void shouldRejectInsufficientStock() {

        Mockito.when(inventoryRepository.reserveStock("BRAKEPAD101", 20))
                .thenReturn(0);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> inventoryService.reserveStock("BRAKEPAD101", 20)
        );

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());

        verify(inventoryRepository, never())
                .findByProductId(anyString());
    }
    @Test
    void shouldRejectInvalidQuantity() {

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> inventoryService.reserveStock("BRAKEPAD101", -2)
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());

        verifyNoInteractions(inventoryRepository);
    }
}