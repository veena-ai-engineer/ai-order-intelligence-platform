package inventory.service.com.repository;

import inventory.service.com.entity.Inventory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface InventoryRepository
        extends JpaRepository<Inventory, Long> {

    Optional<Inventory> findByProductId(String productId);
    @Modifying
    @Query("""
    UPDATE Inventory i
    SET i.availableQuantity = i.availableQuantity - :quantity
    WHERE i.productId = :productId
    AND i.availableQuantity >= :quantity
    """)
    int reserveStock(
            @Param("productId") String productId,
            @Param("quantity") int quantity
    );
}
