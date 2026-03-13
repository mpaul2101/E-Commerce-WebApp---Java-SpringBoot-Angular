package com.proiect.magazin;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Clasa principală a aplicației Spring Boot.
 * <p>
 * Sistem de Gestiune Inventar și Comenzi - Proiect Programare 3
 * </p>
 * 
 * @author Student P3
 * @version 1.0.0
 */
@SpringBootApplication
public class MagazinApplication {

    /**
     * Punctul de intrare în aplicație.
     * 
     * @param args argumentele liniei de comandă
     */
    public static void main(String[] args) {
        SpringApplication.run(MagazinApplication.class, args);
    }
}
