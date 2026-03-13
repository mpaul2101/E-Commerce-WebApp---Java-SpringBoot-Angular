package com.proiect.magazin.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Entitate JPA care reprezintă o comandă plasată de un client.
 * <p>
 * O comandă conține mai multe detalii de comandă (relație OneToMany cu OrderDetail).
 * Folosim numele "orders" pentru tabel deoarece "order" este cuvânt rezervat SQL.
 * </p>
 * 
 * @author Student P3
 * @version 1.0.0
 */
@Entity
@Table(name = "orders")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Order {

    /**
     * Identificatorul unic al comenzii (cheie primară).
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Numele clientului care a plasat comanda.
     */
    @Column(name = "nume_client", nullable = false, length = 150)
    private String numeClient;

    /**
     * Data și ora la care a fost plasată comanda.
     */
    @Column(name = "data_comanda", nullable = false)
    private LocalDateTime dataComanda;

    /**
     * Lista detaliilor comenzii (produsele și cantitățile comandate).
     * Relație bidirecțională OneToMany cu OrderDetail.
     */
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<OrderDetail> orderDetails = new ArrayList<>();

    /**
     * Constructor pentru crearea unei comenzi noi.
     * 
     * @param numeClient   numele clientului
     * @param dataComanda  data și ora comenzii
     */
    public Order(String numeClient, LocalDateTime dataComanda) {
        this.numeClient = numeClient;
        this.dataComanda = dataComanda;
    }

    /**
     * Adaugă un detaliu de comandă și setează relația bidirecțională.
     * 
     * @param detail detaliul de comandă de adăugat
     */
    public void addOrderDetail(OrderDetail detail) {
        orderDetails.add(detail);
        detail.setOrder(this);
    }

    /**
     * Elimină un detaliu de comandă și resetează relația bidirecțională.
     * 
     * @param detail detaliul de comandă de eliminat
     */
    public void removeOrderDetail(OrderDetail detail) {
        orderDetails.remove(detail);
        detail.setOrder(null);
    }
}
