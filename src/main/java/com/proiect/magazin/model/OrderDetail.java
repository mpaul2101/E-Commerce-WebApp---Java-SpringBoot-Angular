package com.proiect.magazin.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

/**
 * Entitate JPA care reprezintă un detaliu al unei comenzi.
 * <p>
 * Fiecare OrderDetail face legătura între o comandă și un produs,
 * specificând cantitatea comandată din produsul respectiv.
 * </p>
 * 
 * @author Student P3
 * @version 1.0.0
 */
@Entity
@Table(name = "order_details")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderDetail {

    /**
     * Identificatorul unic al detaliului comenzii (cheie primară).
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Cantitatea comandată din produs.
     */
    @Column(nullable = false)
    private Integer cantitate;

    /**
     * Produsul comandat.
     * Relație ManyToOne cu Product.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    /**
     * Comanda din care face parte acest detaliu.
     * Relație ManyToOne cu Order.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    /**
     * Constructor pentru crearea unui detaliu de comandă.
     * 
     * @param cantitate cantitatea comandată
     * @param product   produsul comandat
     */
    public OrderDetail(Integer cantitate, Product product) {
        this.cantitate = cantitate;
        this.product = product;
    }
}
