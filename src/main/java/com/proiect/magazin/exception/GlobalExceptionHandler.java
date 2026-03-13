package com.proiect.magazin.exception;

import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

/**
 * Handler global pentru excepții în aplicație.
 * <p>
 * Interceptează excepțiile aruncate în controlere și afișează
 * pagini de eroare corespunzătoare utilizatorului.
 * </p>
 * 
 * @author Student P3
 * @version 1.0.0
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Handler pentru excepția de stoc insuficient.
     * 
     * @param ex    excepția aruncată
     * @param model modelul pentru view
     * @return numele template-ului de eroare
     */
    @ExceptionHandler(InsufficientStockException.class)
    public String handleInsufficientStock(InsufficientStockException ex, Model model) {
        model.addAttribute("errorTitle", "Stoc Insuficient");
        model.addAttribute("errorMessage", ex.getMessage());
        model.addAttribute("errorType", "warning");
        return "error";
    }

    /**
     * Handler pentru excepția de resursă negăsită.
     * 
     * @param ex    excepția aruncată
     * @param model modelul pentru view
     * @return numele template-ului de eroare
     */
    @ExceptionHandler(ResourceNotFoundException.class)
    public String handleResourceNotFound(ResourceNotFoundException ex, Model model) {
        model.addAttribute("errorTitle", "Resursă Negăsită");
        model.addAttribute("errorMessage", ex.getMessage());
        model.addAttribute("errorType", "danger");
        return "error";
    }

    /**
     * Handler pentru excepția de comandă invalidă.
     * 
     * @param ex    excepția aruncată
     * @param model modelul pentru view
     * @return numele template-ului de eroare
     */
    @ExceptionHandler(InvalidOrderException.class)
    public String handleInvalidOrder(InvalidOrderException ex, Model model) {
        model.addAttribute("errorTitle", "Comandă Invalidă");
        model.addAttribute("errorMessage", ex.getMessage());
        model.addAttribute("errorType", "warning");
        return "error";
    }

    /**
     * Handler pentru excepții generale.
     * 
     * @param ex    excepția aruncată
     * @param model modelul pentru view
     * @return numele template-ului de eroare
     */
    @ExceptionHandler(Exception.class)
    public String handleGeneral(Exception ex, Model model) {
        model.addAttribute("errorTitle", "Eroare");
        model.addAttribute("errorMessage", "A apărut o eroare neașteptată: " + ex.getMessage());
        model.addAttribute("errorType", "danger");
        return "error";
    }
}
