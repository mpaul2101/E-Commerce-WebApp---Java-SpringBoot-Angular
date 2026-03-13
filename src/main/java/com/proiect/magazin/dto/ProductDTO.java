package com.proiect.magazin.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;

/**
 * DTO pentru afișarea informațiilor despre un produs.
 * <p>
 * Folosit pentru a transfera date despre produse către frontend,
 * incluzând numele categoriei pentru afișare.
 * </p>
 * 
 * @author Student P3
 * @version 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductDTO {

    /**
     * ID-ul produsului.
     */
    private Long id;

    /**
     * Numele produsului.
     */
    private String nume;

    /**
     * Prețul produsului.
     */
    private BigDecimal pret;

    /**
     * Stocul disponibil.
     */
    private Integer stoc;

    /**
     * Numele categoriei din care face parte produsul.
     */
    private String numeCategorie;
}
