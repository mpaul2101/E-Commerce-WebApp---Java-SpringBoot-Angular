package com.proiect.magazin.repository;

import com.proiect.magazin.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository pentru operații CRUD pe entitatea Product.
 * <p>
 * Extinde JpaRepository pentru a avea acces la metodele standard de persistență.
 * </p>
 * 
 * @author Student P3
 * @version 1.0.0
 */
@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    /**
     * Găsește toate produsele dintr-o categorie.
     * 
     * @param categoryId id-ul categoriei
     * @return lista de produse din categoria specificată
     */
    List<Product> findByCategoryId(Long categoryId);

    /**
     * Găsește toate produsele care au stoc mai mare decât zero.
     * 
     * @return lista de produse disponibile în stoc
     */
    List<Product> findByStocGreaterThan(Integer stoc);

    /**
     * Găsește toate produsele cu fetch pentru categorie (evită N+1).
     * 
     * @return lista de produse cu categoria încărcată
     */
    @Query("SELECT p FROM Product p JOIN FETCH p.category")
    List<Product> findAllWithCategory();
}
