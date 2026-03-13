package com.proiect.magazin.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * DTO pentru plasarea unei comenzi noi.
 * <p>
 * Conține datele necesare pentru crearea unei comenzi:
 * numele clientului și lista de produse comandate.
 * </p>
 * 
 * @author Student P3
 * @version 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PlaceOrderDTO {

    /**
     * Numele clientului care plasează comanda.
     */
    @NotBlank(message = "Numele clientului este obligatoriu")
    @Size(min = 2, max = 150, message = "Numele trebuie să aibă între 2 și 150 caractere")
    private String numeClient;

    /**
     * Lista de articole comandate.
     */
    @NotEmpty(message = "Comanda trebuie să conțină cel puțin un produs")
    @Valid
    private List<OrderItemDTO> items = new ArrayList<>();
}
