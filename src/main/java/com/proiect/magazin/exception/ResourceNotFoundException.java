package com.proiect.magazin.exception;

/**
 * Excepție personalizată aruncată când o resursă nu este găsită.
 * <p>
 * Această excepție este aruncată când se încearcă accesarea unei
 * resurse (produs, categorie, comandă) care nu există în baza de date.
 * </p>
 * 
 * @author Student P3
 * @version 1.0.0
 */
public class ResourceNotFoundException extends RuntimeException {

    /**
     * Numele resursei care nu a fost găsită.
     */
    private final String resourceName;

    /**
     * ID-ul resursei căutate.
     */
    private final Long resourceId;

    /**
     * Constructor cu mesaj.
     * 
     * @param message mesajul de eroare
     */
    public ResourceNotFoundException(String message) {
        super(message);
        this.resourceName = null;
        this.resourceId = null;
    }

    /**
     * Constructor complet cu detalii despre resursă.
     * 
     * @param resourceName numele tipului de resursă
     * @param resourceId   ID-ul resursei căutate
     */
    public ResourceNotFoundException(String resourceName, Long resourceId) {
        super(String.format("%s cu ID-ul %d nu a fost găsit(ă)", resourceName, resourceId));
        this.resourceName = resourceName;
        this.resourceId = resourceId;
    }

    /**
     * @return numele resursei
     */
    public String getResourceName() {
        return resourceName;
    }

    /**
     * @return ID-ul resursei
     */
    public Long getResourceId() {
        return resourceId;
    }
}
