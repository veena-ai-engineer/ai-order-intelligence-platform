package inventory.service.com.dto;


import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class InventoryRequest {

    @NotBlank
    private String productId;

    @NotNull
    @Min(0)
    private Integer availableQuantity;
}
