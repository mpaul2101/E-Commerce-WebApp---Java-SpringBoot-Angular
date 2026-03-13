package com.proiect.magazin.service;

import com.proiect.magazin.dto.OrderItemDTO;
import com.proiect.magazin.dto.PlaceOrderDTO;
import com.proiect.magazin.exception.InsufficientStockException;
import com.proiect.magazin.exception.InvalidOrderException;
import com.proiect.magazin.exception.ResourceNotFoundException;
import com.proiect.magazin.model.Order;
import com.proiect.magazin.model.OrderDetail;
import com.proiect.magazin.model.Product;
import com.proiect.magazin.repository.OrderRepository;
import com.proiect.magazin.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Serviciu pentru gestionarea comenzilor.
 * <p>
 * Oferă metode pentru plasarea comenzilor, validarea stocului
 * și actualizarea automată a inventarului. Include logica
 * de business principală pentru sistemul de comenzi.
 * </p>
 * 
 * @author Student P3
 * @version 1.0.0
 */
@Service
@Transactional
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;

    /**
     * Constructor pentru injectarea dependențelor.
     * 
     * @param orderRepository   repository-ul pentru comenzi
     * @param productRepository repository-ul pentru produse
     */
    public OrderService(OrderRepository orderRepository, ProductRepository productRepository) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
    }

    /**
     * Plasează o comandă nouă cu verificare de stoc și actualizare automată.
     * <p>
     * Această metodă implementează logica principală de business:
     * <ol>
     *   <li>Validează cantitățile (nu permite valori <= 0)</li>
     *   <li>Verifică existența produselor</li>
     *   <li>Verifică disponibilitatea stocului pentru fiecare produs</li>
     *   <li>Scade automat stocul din inventar</li>
     *   <li>Salvează comanda cu toate detaliile</li>
     * </ol>
     * Dacă oricare verificare eșuează, întreaga tranzacție este anulată (rollback).
     * </p>
     * 
     * @param orderDTO DTO-ul care conține datele comenzii (client și produse)
     * @return comanda salvată cu ID-ul generat
     * @throws InvalidOrderException       dacă comanda conține cantități invalide (<=0)
     * @throws ResourceNotFoundException   dacă un produs din comandă nu există
     * @throws InsufficientStockException  dacă stocul este insuficient pentru un produs
     */
    @Transactional
    public Order placeOrder(PlaceOrderDTO orderDTO) {
        // Validare: verifică dacă comanda are articole
        if (orderDTO.getItems() == null || orderDTO.getItems().isEmpty()) {
            throw new InvalidOrderException("Comanda trebuie să conțină cel puțin un produs");
        }

        // Validare: verifică cantitățile (nu permite valori negative sau zero)
        for (OrderItemDTO item : orderDTO.getItems()) {
            if (item.getCantitate() == null || item.getCantitate() <= 0) {
                throw new InvalidOrderException(
                        "Cantitatea trebuie să fie un număr pozitiv mai mare decât zero");
            }
        }

        // Creează comanda nouă
        Order order = new Order();
        order.setNumeClient(orderDTO.getNumeClient());
        order.setDataComanda(LocalDateTime.now());

        // Procesează fiecare articol din comandă
        for (OrderItemDTO item : orderDTO.getItems()) {
            // Găsește produsul
            Product product = productRepository.findById(item.getProductId())
                    .orElseThrow(() -> new ResourceNotFoundException("Produsul", item.getProductId()));

            // Verifică stocul disponibil
            if (product.getStoc() < item.getCantitate()) {
                throw new InsufficientStockException(
                        product.getNume(),
                        product.getStoc(),
                        item.getCantitate()
                );
            }

            // Scade stocul din inventar
            product.setStoc(product.getStoc() - item.getCantitate());
            productRepository.save(product);

            // Adaugă detaliul la comandă
            OrderDetail detail = new OrderDetail(item.getCantitate(), product);
            order.addOrderDetail(detail);
        }

        // Salvează și returnează comanda
        return orderRepository.save(order);
    }

    /**
     * Returnează toate comenzile din baza de date.
     * <p>
     * Metodă read-only pentru listarea comenzilor cu detaliile incluse.
     * </p>
     * 
     * @return lista tuturor comenzilor
     */
    @Transactional(readOnly = true)
    public List<Order> getAllOrders() {
        return orderRepository.findAllWithDetails();
    }

    /**
     * Găsește o comandă după ID.
     * <p>
     * Aruncă ResourceNotFoundException dacă comanda nu există.
     * </p>
     * 
     * @param id ID-ul comenzii căutate
     * @return comanda găsită
     * @throws ResourceNotFoundException dacă comanda nu există
     */
    @Transactional(readOnly = true)
    public Order getOrderById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Comanda", id));
    }

    /**
     * Returnează comenzile unui client specific.
     * 
     * @param numeClient numele clientului
     * @return lista comenzilor clientului
     */
    @Transactional(readOnly = true)
    public List<Order> getOrdersByClient(String numeClient) {
        return orderRepository.findByNumeClient(numeClient);
    }

    /**
     * Șterge o comandă după ID.
     * <p>
     * Notă: această operație NU restaurează stocul.
     * </p>
     * 
     * @param id ID-ul comenzii de șters
     * @throws ResourceNotFoundException dacă comanda nu există
     */
    public void deleteOrder(Long id) {
        if (!orderRepository.existsById(id)) {
            throw new ResourceNotFoundException("Comanda", id);
        }
        orderRepository.deleteById(id);
    }
}
