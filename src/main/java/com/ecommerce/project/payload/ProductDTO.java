package com.ecommerce.project.payload;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductDTO {
    private Long productId;
    @NotBlank(message = "productName should not be blank")
    @Size(min = 3,message = "productName should be min 3 char")
    private String productName;
    private String image;
    @NotBlank(message = "Product Description should not be blank")
    @Size(min = 6,message = "Product Description should be min 6 char")
    private String description;
    private Integer quantity;
    private Double price;
    private Double discount;
    private Double specialPrice;
}
