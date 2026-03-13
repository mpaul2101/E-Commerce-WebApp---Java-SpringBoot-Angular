package com.proiect.magazin.service;

import com.proiect.magazin.dto.ProductDTO;
import com.proiect.magazin.model.Product;
import com.proiect.magazin.model.Category;
import com.proiect.magazin.repository.ProductRepository;
import com.proiect.magazin.repository.CategoryRepository;
import com.proiect.magazin.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Serviciu pentru gestionarea produselor din inventar.
 * <p>
 * Oferă metode pentru operațiile CRUD pe produse, conversie
 * în DTO-uri și gestionarea stocului.
 * </p>
 * 
 * @author Student P3
 * @version 1.0.0
 */
@Service
@Transactional
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    /**
     * Constructor pentru injectarea dependențelor.
     * 
     * @param productRepository  repository-ul pentru produse
     * @param categoryRepository repository-ul pentru categorii
     */
    public ProductService(ProductRepository productRepository, CategoryRepository categoryRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }

    /**
     * Returnează toate produsele din baza de date.
     * <p>
     * Metodă read-only pentru listarea produselor cu categoria inclusă.
     * </p>
     * 
     * @return lista tuturor produselor
     */
    @Transactional(readOnly = true)
    public List<Product> getAllProducts() {
        return productRepository.findAllWithCategory();
    }

    /**
     * Returnează toate produsele ca DTO-uri pentru afișare.
     * <p>
     * Convertește entitățile Product în ProductDTO pentru a fi
     * utilizate în view-uri Thymeleaf.
     * </p>
     * 
     * @return lista de ProductDTO
     */
    @Transactional(readOnly = true)
    public List<ProductDTO> getAllProductDTOs() {
        return productRepository.findAllWithCategory().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Găsește un produs după ID.
     * <p>
     * Aruncă ResourceNotFoundException dacă produsul nu există.
     * </p>
     * 
     * @param id ID-ul produsului căutat
     * @return produsul găsit
     * @throws ResourceNotFoundException dacă produsul nu există
     */
    @Transactional(readOnly = true)
    public Product getProductById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Produsul", id));
    }

    /**
     * Salvează un produs nou sau actualizează unul existent.
     * <p>
     * Operație tranzacțională care persistă produsul în baza de date.
     * </p>
     * 
     * @param product produsul de salvat
     * @return produsul salvat cu ID-ul generat (dacă e nou)
     */
    public Product saveProduct(Product product) {
        return productRepository.save(product);
    }

    /**
     * Creează un produs nou cu categoria specificată.
     * <p>
     * Verifică existența categoriei înainte de a salva produsul.
     * </p>
     * 
     * @param product    produsul de creat
     * @param categoryId ID-ul categoriei
     * @return produsul creat
     * @throws ResourceNotFoundException dacă categoria nu există
     */
    public Product createProduct(Product product, Long categoryId) {
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Categoria", categoryId));
        product.setCategory(category);
        return productRepository.save(product);
    }

    /**
     * Șterge un produs după ID.
     * 
     * @param id ID-ul produsului de șters
     * @throws ResourceNotFoundException dacă produsul nu există
     */
    public void deleteProduct(Long id) {
        if (!productRepository.existsById(id)) {
            throw new ResourceNotFoundException("Produsul", id);
        }
        productRepository.deleteById(id);
    }

    /**
     * Returnează produsele disponibile în stoc (stoc > 0).
     * <p>
     * Util pentru afișarea produselor care pot fi comandate.
     * </p>
     * 
     * @return lista produselor disponibile
     */
    @Transactional(readOnly = true)
    public List<Product> getAvailableProducts() {
        return productRepository.findByStocGreaterThan(0);
    }

    /**
     * Convertește o entitate Product în ProductDTO.
     * <p>
     * Metodă helper pentru transformarea datelor pentru view.
     * </p>
     * 
     * @param product entitatea de convertit
     * @return ProductDTO corespunzător
     */
    private ProductDTO convertToDTO(Product product) {
        return new ProductDTO(
                product.getId(),
                product.getNume(),
                product.getPret(),
                product.getStoc(),
                product.getCategory().getNume()
        );
    }
}
