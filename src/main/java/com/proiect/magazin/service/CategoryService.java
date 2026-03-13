package com.proiect.magazin.service;

import com.proiect.magazin.model.Category;
import com.proiect.magazin.repository.CategoryRepository;
import com.proiect.magazin.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Serviciu pentru gestionarea categoriilor de produse.
 * <p>
 * Oferă metode pentru operațiile CRUD pe categorii și
 * încapsulează logica de business asociată.
 * </p>
 * 
 * @author Student P3
 * @version 1.0.0
 */
@Service
@Transactional
public class CategoryService {

    private final CategoryRepository categoryRepository;

    /**
     * Constructor pentru injectarea dependențelor.
     * 
     * @param categoryRepository repository-ul pentru categorii
     */
    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    /**
     * Returnează toate categoriile din baza de date.
     * <p>
     * Metodă read-only pentru listarea categoriilor.
     * </p>
     * 
     * @return lista tuturor categoriilor
     */
    @Transactional(readOnly = true)
    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    /**
     * Găsește o categorie după ID.
     * <p>
     * Aruncă ResourceNotFoundException dacă categoria nu există.
     * </p>
     * 
     * @param id ID-ul categoriei căutate
     * @return categoria găsită
     * @throws ResourceNotFoundException dacă categoria nu există
     */
    @Transactional(readOnly = true)
    public Category getCategoryById(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Categoria", id));
    }

    /**
     * Salvează o categorie nouă sau actualizează una existentă.
     * <p>
     * Operație tranzacțională care persistă categoria în baza de date.
     * </p>
     * 
     * @param category categoria de salvat
     * @return categoria salvată cu ID-ul generat (dacă e nouă)
     */
    public Category saveCategory(Category category) {
        return categoryRepository.save(category);
    }

    /**
     * Șterge o categorie după ID.
     * <p>
     * Atenție: va șterge și toate produsele asociate (cascade).
     * </p>
     * 
     * @param id ID-ul categoriei de șters
     * @throws ResourceNotFoundException dacă categoria nu există
     */
    public void deleteCategory(Long id) {
        if (!categoryRepository.existsById(id)) {
            throw new ResourceNotFoundException("Categoria", id);
        }
        categoryRepository.deleteById(id);
    }
}
