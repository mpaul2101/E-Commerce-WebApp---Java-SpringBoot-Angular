package com.proiect.magazin.controller;

import com.proiect.magazin.dto.*;
import com.proiect.magazin.model.Order;
import com.proiect.magazin.model.OrderDetail;
import com.proiect.magazin.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * REST API controller for order operations.
 * Exposes endpoints consumed by the Angular frontend.
 */
@RestController
@RequestMapping("/api/orders")
@CrossOrigin(origins = "http://localhost:4200")
public class OrderRestController {

    private final OrderService orderService;

    public OrderRestController(OrderService orderService) {
        this.orderService = orderService;
    }

    /**
     * GET /api/orders — returns all orders with details.
     */
    @GetMapping
    public ResponseEntity<List<OrderDTO>> getAllOrders() {
        List<OrderDTO> orders = orderService.getAllOrders().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(orders);
    }

    /**
     * GET /api/orders/{id} — returns a single order by ID.
     */
    @GetMapping("/{id}")
    public ResponseEntity<OrderDTO> getOrderById(@PathVariable Long id) {
        Order order = orderService.getOrderById(id);
        return ResponseEntity.ok(convertToDTO(order));
    }

    /**
     * POST /api/orders — places a new order.
     */
    @PostMapping
    public ResponseEntity<OrderDTO> placeOrder(@Valid @RequestBody PlaceOrderDTO orderDTO) {
        Order savedOrder = orderService.placeOrder(orderDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(convertToDTO(savedOrder));
    }

    /**
     * DELETE /api/orders/{id} — deletes an order.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteOrder(@PathVariable Long id) {
        orderService.deleteOrder(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Convert Order entity to OrderDTO.
     */
    private OrderDTO convertToDTO(Order order) {
        List<OrderDetailDTO> items = order.getOrderDetails().stream()
                .map(this::convertDetailToDTO)
                .collect(Collectors.toList());
        return new OrderDTO(
                order.getId(),
                order.getNumeClient(),
                order.getDataComanda(),
                items
        );
    }

    /**
     * Convert OrderDetail entity to OrderDetailDTO.
     */
    private OrderDetailDTO convertDetailToDTO(OrderDetail detail) {
        return new OrderDetailDTO(
                detail.getId(),
                detail.getProduct().getId(),
                detail.getProduct().getNume(),
                detail.getCantitate(),
                detail.getProduct().getPret()
        );
    }
}
