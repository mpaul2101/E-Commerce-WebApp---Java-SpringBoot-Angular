package com.proiect.magazin.controller;

import com.proiect.magazin.dto.OrderItemDTO;
import com.proiect.magazin.dto.PlaceOrderDTO;
import com.proiect.magazin.dto.ProductDTO;
import com.proiect.magazin.model.Order;
import com.proiect.magazin.service.OrderService;
import com.proiect.magazin.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

/**
 * Controller principal pentru interfața web a aplicației.
 * <p>
 * Gestionează cererile HTTP pentru:
 * <ul>
 *   <li>Pagina principală cu lista de produse</li>
 *   <li>Formularul de plasare a comenzilor</li>
 *   <li>Pagina de raport cu stocul actualizat</li>
 * </ul>
 * </p>
 * 
 * @author Student P3
 * @version 1.0.0
 */
@Controller
public class MainController {

    private final ProductService productService;
    private final OrderService orderService;

    /**
     * Constructor pentru injectarea dependențelor.
     * 
     * @param productService serviciul pentru produse
     * @param orderService   serviciul pentru comenzi
     */
    public MainController(ProductService productService, OrderService orderService) {
        this.productService = productService;
        this.orderService = orderService;
    }

    /**
     * Afișează pagina principală cu lista de produse.
     * <p>
     * Încarcă toate produsele din baza de date și le transmite
     * către template-ul Thymeleaf pentru afișare în tabel.
     * </p>
     * 
     * @param model modelul Spring MVC pentru transmiterea datelor către view
     * @return numele template-ului de randat ("index")
     */
    @GetMapping("/")
    public String home(Model model) {
        List<ProductDTO> products = productService.getAllProductDTOs();
        model.addAttribute("products", products);
        model.addAttribute("orderDTO", new PlaceOrderDTO());
        return "index";
    }

    /**
     * Afișează formularul pentru plasarea unei comenzi.
     * <p>
     * Pregătește modelul cu lista de produse disponibile
     * și un DTO gol pentru formularul de comandă.
     * </p>
     * 
     * @param model modelul Spring MVC
     * @return numele template-ului de randat ("order-form")
     */
    @GetMapping("/comanda")
    public String showOrderForm(Model model) {
        List<ProductDTO> products = productService.getAllProductDTOs();
        PlaceOrderDTO orderDTO = new PlaceOrderDTO();
        // Pre-populează cu un articol gol
        orderDTO.getItems().add(new OrderItemDTO());
        
        model.addAttribute("products", products);
        model.addAttribute("orderDTO", orderDTO);
        return "order-form";
    }

    /**
     * Procesează plasarea unei comenzi noi.
     * <p>
     * Validează datele din formular și, dacă sunt corecte,
     * plasează comanda prin serviciul de comenzi. În caz de
     * succes, redirecționează către pagina de succes.
     * În caz de eroare de validare, reafișează formularul.
     * </p>
     * 
     * @param orderDTO           DTO-ul cu datele comenzii din formular
     * @param bindingResult      rezultatul validării
     * @param model              modelul Spring MVC
     * @param redirectAttributes atribute pentru redirecționare
     * @return redirecționare către pagina de succes sau înapoi la formular
     */
    @PostMapping("/comanda")
    public String placeOrder(@Valid @ModelAttribute("orderDTO") PlaceOrderDTO orderDTO,
                             BindingResult bindingResult,
                             Model model,
                             RedirectAttributes redirectAttributes) {
        
        if (bindingResult.hasErrors()) {
            List<ProductDTO> products = productService.getAllProductDTOs();
            model.addAttribute("products", products);
            return "order-form";
        }

        Order savedOrder = orderService.placeOrder(orderDTO);
        redirectAttributes.addFlashAttribute("successMessage", 
                "Comanda #" + savedOrder.getId() + " a fost plasată cu succes!");
        return "redirect:/succes";
    }

    /**
     * Afișează pagina de succes după plasarea unei comenzi.
     * 
     * @return numele template-ului de randat ("succes")
     */
    @GetMapping("/succes")
    public String orderSuccess() {
        return "succes";
    }

    /**
     * Afișează pagina de raport cu stocul actualizat.
     * <p>
     * Încarcă toate produsele și comenzile pentru afișare
     * în raportul de inventar.
     * </p>
     * 
     * @param model modelul Spring MVC
     * @return numele template-ului de randat ("raport")
     */
    @GetMapping("/raport")
    public String showReport(Model model) {
        List<ProductDTO> products = productService.getAllProductDTOs();
        List<Order> orders = orderService.getAllOrders();
        
        model.addAttribute("products", products);
        model.addAttribute("orders", orders);
        return "raport";
    }

    /**
     * Afișează lista tuturor comenzilor.
     * 
     * @param model modelul Spring MVC
     * @return numele template-ului de randat ("comenzi")
     */
    @GetMapping("/comenzi")
    public String listOrders(Model model) {
        List<Order> orders = orderService.getAllOrders();
        model.addAttribute("orders", orders);
        return "comenzi";
    }
}
