package com.example.ecommerce.dto;

import jakarta.validation.constraints.*;
import lombok.*;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderDto {
    @NotNull
    private List<OrderLine> items;

    @Data
    public static class OrderLine {
        @NotNull
        private Long itemId;
        @NotNull @Min(1)
        private Integer quantity;
    }
}
