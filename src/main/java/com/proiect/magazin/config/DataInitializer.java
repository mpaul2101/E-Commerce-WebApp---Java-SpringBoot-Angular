package com.proiect.magazin.config;

import com.proiect.magazin.model.Category;
import com.proiect.magazin.model.Product;
import com.proiect.magazin.repository.CategoryRepository;
import com.proiect.magazin.repository.ProductRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;

/**
 * Configurație pentru încărcarea datelor inițiale în baza de date.
 * <p>
 * Populează baza de date H2 cu categorii și produse de test
 * la pornirea aplicației.
 * </p>
 * 
 * @author Student P3
 * @version 1.0.0
 */
@Configuration
public class DataInitializer {

    /**
     * Creează un CommandLineRunner care populează baza de date la startup.
     * 
     * @param categoryRepository repository-ul pentru categorii
     * @param productRepository  repository-ul pentru produse
     * @return CommandLineRunner pentru inițializarea datelor
     */
    @Bean
    CommandLineRunner initDatabase(CategoryRepository categoryRepository, 
                                   ProductRepository productRepository) {
        return args -> {
            // Creează categorii
            Category electronice = categoryRepository.save(new Category("Electronice"));
            Category imbracaminte = categoryRepository.save(new Category("Imbracaminte"));
            Category alimente = categoryRepository.save(new Category("Alimente"));
            Category papetarie = categoryRepository.save(new Category("Papetarie"));

            // Creează produse pentru categoria Electronice
            productRepository.save(new Product("Laptop", new BigDecimal("3500.00"), 10, electronice));
            productRepository.save(new Product("Mouse", new BigDecimal("75.50"), 50, electronice));
            productRepository.save(new Product("Tastatura", new BigDecimal("250.00"), 25, electronice));
            productRepository.save(new Product("Monitor", new BigDecimal("800.00"), 15, electronice));

            // Creează produse pentru categoria Imbracaminte
            productRepository.save(new Product("Tricou", new BigDecimal("45.00"), 100, imbracaminte));
            productRepository.save(new Product("Blugi", new BigDecimal("120.00"), 40, imbracaminte));
            productRepository.save(new Product("Geaca", new BigDecimal("350.00"), 20, imbracaminte));

            // Creează produse pentru categoria Alimente
            productRepository.save(new Product("Ciocolata", new BigDecimal("15.00"), 200, alimente));
            productRepository.save(new Product("Cafea", new BigDecimal("55.00"), 80, alimente));
            productRepository.save(new Product("Ceai", new BigDecimal("25.00"), 60, alimente));

            // Creează produse pentru categoria Papetarie
            productRepository.save(new Product("Caiet", new BigDecimal("8.50"), 150, papetarie));
            productRepository.save(new Product("Pix", new BigDecimal("12.00"), 200, papetarie));
            productRepository.save(new Product("Markere", new BigDecimal("35.00"), 45, papetarie));

            System.out.println("Date incarcate: " + categoryRepository.count() + " categorii, " + productRepository.count() + " produse");
        };
    }
}
