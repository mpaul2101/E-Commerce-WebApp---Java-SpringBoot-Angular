package com.proiect.magazin.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;

/**
 * Entitate JPA care reprezintă un produs din inventar.
 * <p>
 * Fiecare produs aparține unei categorii (relație ManyToOne)
 * și poate fi inclus în mai multe detalii de comandă.
 * </p>
 * 
 * @author Student P3
 * @version 1.0.0
 */
@Entity
@Table(name = "products")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Product {

    /**
     * Identificatorul unic al produsului (cheie primară).
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Numele produsului.
     */
    @Column(nullable = false, length = 150)
    private String nume;

    /**
     * Prețul produsului.
     */
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal pret;

    /**
     * Stocul disponibil pentru produs.
     */
    @Column(nullable = false)
    private Integer stoc;

    /**
     * Categoria din care face parte produsul.
     * Relație ManyToOne cu Category.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    /**
     * Constructor fără id (pentru crearea de produse noi).
     * 
     * @param nume      numele produsului
     * @param pret      prețul produsului
     * @param stoc      stocul inițial
     * @param category  categoria produsului
     */
    public Product(String nume, BigDecimal pret, Integer stoc, Category category) {
        this.nume = nume;
        this.pret = pret;
        this.stoc = stoc;
        this.category = category;
    }
}
