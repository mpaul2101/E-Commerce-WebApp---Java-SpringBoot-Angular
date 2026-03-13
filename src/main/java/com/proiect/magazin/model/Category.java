package com.proiect.magazin.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * Entitate JPA care reprezintă o categorie de produse.
 * <p>
 * Fiecare categorie poate conține mai multe produse (relație OneToMany).
 * </p>
 * 
 * @author Student P3
 * @version 1.0.0
 */
@Entity
@Table(name = "categories")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Category {

    /**
     * Identificatorul unic al categoriei (cheie primară).
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Numele categoriei.
     */
    @Column(nullable = false, length = 100)
    private String nume;

    /**
     * Lista produselor din această categorie.
     * Relație bidirecțională OneToMany cu Product.
     */
    @OneToMany(mappedBy = "category", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Product> products = new ArrayList<>();

    /**
     * Constructor cu nume.
     * 
     * @param nume numele categoriei
     */
    public Category(String nume) {
        this.nume = nume;
    }
}
