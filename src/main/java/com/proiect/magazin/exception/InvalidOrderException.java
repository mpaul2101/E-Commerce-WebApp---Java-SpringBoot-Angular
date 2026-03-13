package com.proiect.magazin.exception;

/**
 * Excepție personalizată aruncată când o comandă este invalidă.
 * <p>
 * Această excepție este aruncată când se încearcă plasarea unei
 * comenzi cu date invalide (cantități negative, zero, etc.).
 * </p>
 * 
 * @author Student P3
 * @version 1.0.0
 */
public class InvalidOrderException extends RuntimeException {

    /**
     * Constructor cu mesaj.
     * 
     * @param message mesajul de eroare
     */
    public InvalidOrderException(String message) {
        super(message);
    }

    /**
     * Constructor cu mesaj și cauză.
     * 
     * @param message mesajul de eroare
     * @param cause   cauza excepției
     */
    public InvalidOrderException(String message, Throwable cause) {
        super(message, cause);
    }
}
