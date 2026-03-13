package com.proiect.magazin.repository;

import com.proiect.magazin.model.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository pentru operații CRUD pe entitatea Category.
 * <p>
 * Extinde JpaRepository pentru a avea acces la metodele standard de persistență.
 * </p>
 * 
 * @author Student P3
 * @version 1.0.0
 */
@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {

    /**
     * Găsește o categorie după nume.
     * 
     * @param nume numele categoriei căutate
     * @return Optional conținând categoria dacă există
     */
    Optional<Category> findByNume(String nume);
}
