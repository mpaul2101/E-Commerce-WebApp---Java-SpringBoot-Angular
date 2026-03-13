package com.proiect.magazin.repository;

import com.proiect.magazin.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository pentru operații CRUD pe entitatea Order.
 * <p>
 * Extinde JpaRepository pentru a avea acces la metodele standard de persistență.
 * </p>
 * 
 * @author Student P3
 * @version 1.0.0
 */
@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    /**
     * Găsește toate comenzile unui client după nume.
     * 
     * @param numeClient numele clientului
     * @return lista de comenzi ale clientului
     */
    List<Order> findByNumeClient(String numeClient);

    /**
     * Găsește comenzile plasate într-un interval de timp.
     * 
     * @param start data de început
     * @param end   data de sfârșit
     * @return lista de comenzi din intervalul specificat
     */
    List<Order> findByDataComandaBetween(LocalDateTime start, LocalDateTime end);

    /**
     * Găsește toate comenzile cu detaliile încărcate (evită N+1).
     * 
     * @return lista de comenzi cu detaliile încărcate
     */
    @Query("SELECT DISTINCT o FROM Order o LEFT JOIN FETCH o.orderDetails od LEFT JOIN FETCH od.product")
    List<Order> findAllWithDetails();
}
