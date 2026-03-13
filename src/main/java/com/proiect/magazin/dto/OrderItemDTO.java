package com.proiect.magazin.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

/**
 * DTO pentru un articol dintr-o comandă.
 * <p>
 * Folosit pentru transferul datelor între frontend și backend
 * la plasarea unei comenzi.
 * </p>
 * 
 * @author Student P3
 * @version 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderItemDTO {

    /**
     * ID-ul produsului comandat.
     */
    @NotNull(message = "ID-ul produsului este obligatoriu")
    private Long productId;

    /**
     * Cantitatea comandată (minim 1).
     */
    @NotNull(message = "Cantitatea este obligatorie")
    @Min(value = 1, message = "Cantitatea trebuie să fie cel puțin 1")
    private Integer cantitate;
}
