package com.proiect.magazin.exception;

/**
 * Excepție personalizată aruncată când stocul este insuficient pentru o comandă.
 * <p>
 * Această excepție este aruncată în serviciul de comenzi când un client
 * încearcă să comande o cantitate mai mare decât stocul disponibil.
 * </p>
 * 
 * @author Student P3
 * @version 1.0.0
 */
public class InsufficientStockException extends RuntimeException {

    /**
     * Numele produsului pentru care stocul este insuficient.
     */
    private final String productName;

    /**
     * Stocul disponibil la momentul excepției.
     */
    private final Integer availableStock;

    /**
     * Cantitatea cerută de client.
     */
    private final Integer requestedQuantity;

    /**
     * Constructor cu mesaj.
     * 
     * @param message mesajul de eroare
     */
    public InsufficientStockException(String message) {
        super(message);
        this.productName = null;
        this.availableStock = null;
        this.requestedQuantity = null;
    }

    /**
     * Constructor complet cu detalii despre stoc.
     * 
     * @param productName       numele produsului
     * @param availableStock    stocul disponibil
     * @param requestedQuantity cantitatea cerută
     */
    public InsufficientStockException(String productName, Integer availableStock, Integer requestedQuantity) {
        super(String.format("Stoc insuficient pentru produsul '%s'. Disponibil: %d, Cerut: %d",
                productName, availableStock, requestedQuantity));
        this.productName = productName;
        this.availableStock = availableStock;
        this.requestedQuantity = requestedQuantity;
    }

    /**
     * @return numele produsului
     */
    public String getProductName() {
        return productName;
    }

    /**
     * @return stocul disponibil
     */
    public Integer getAvailableStock() {
        return availableStock;
    }

    /**
     * @return cantitatea cerută
     */
    public Integer getRequestedQuantity() {
        return requestedQuantity;
    }
}
