
package com.example.indus.Dto;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Getter
@Setter
@NoArgsConstructor
public class CartResponse {

    private Long id;
    private Long foodItemId;
    private String name;
    private String description;
    private Double price;
    private String image;
    private String category;
    private Integer quantity;

    public CartResponse(
            Long id,
            Long foodItemId,
            String name,
            String description,
            Double price,
            String image,
            String category,
            Integer quantity) {

        this.id = id;
        this.foodItemId = foodItemId;
        this.name = name;
        this.description = description;
        this.price = price;
        this.image = image;
        this.category = category;
        this.quantity = quantity;
    }
}
