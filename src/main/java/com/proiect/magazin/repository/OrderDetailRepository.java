package com.proiect.magazin.repository;

import com.proiect.magazin.model.OrderDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository pentru operații CRUD pe entitatea OrderDetail.
 * <p>
 * Extinde JpaRepository pentru a avea acces la metodele standard de persistență.
 * </p>
 * 
 * @author Student P3
 * @version 1.0.0
 */
@Repository
public interface OrderDetailRepository extends JpaRepository<OrderDetail, Long> {

    /**
     * Găsește toate detaliile comenzii pentru o comandă specifică.
     * 
     * @param orderId id-ul comenzii
     * @return lista de detalii ale comenzii
     */
    List<OrderDetail> findByOrderId(Long orderId);

    /**
     * Găsește toate detaliile comenzilor pentru un produs specific.
     * 
     * @param productId id-ul produsului
     * @return lista de detalii care conțin produsul specificat
     */
    List<OrderDetail> findByProductId(Long productId);
}
