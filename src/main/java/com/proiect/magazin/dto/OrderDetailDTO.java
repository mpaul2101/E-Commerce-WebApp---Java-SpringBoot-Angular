package com.proiect.magazin.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;

/**
 * DTO for order detail API responses.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderDetailDTO {
    private Long id;
    private Long productId;
    private String productName;
    private Integer cantitate;
    private BigDecimal pretUnitar;
}
