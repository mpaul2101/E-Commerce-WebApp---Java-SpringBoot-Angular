package com.proiect.magazin.service;

import com.proiect.magazin.dto.OrderItemDTO;
import com.proiect.magazin.dto.PlaceOrderDTO;
import com.proiect.magazin.exception.InsufficientStockException;
import com.proiect.magazin.exception.InvalidOrderException;
import com.proiect.magazin.exception.ResourceNotFoundException;
import com.proiect.magazin.model.Category;
import com.proiect.magazin.model.Order;
import com.proiect.magazin.model.Product;
import com.proiect.magazin.repository.OrderRepository;
import com.proiect.magazin.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Clasă de teste unitare pentru OrderService.
 * <p>
 * Verifică scenariile de succes și eșec pentru plasarea comenzilor,
 * inclusiv validarea stocului și actualizarea automată a inventarului.
 * </p>
 * 
 * @author Student P3
 * @version 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("OrderService Unit Tests")
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private OrderService orderService;

    private Category category;
    private Product product;
    private PlaceOrderDTO orderDTO;

    /**
     * Configurare inițială pentru fiecare test.
     * Creează date de test: categorie, produs și DTO de comandă.
     */
    @BeforeEach
    void setUp() {
        // Creează o categorie de test
        category = new Category();
        category.setId(1L);
        category.setNume("Electronice");

        // Creează un produs de test cu stoc 10
        product = new Product();
        product.setId(1L);
        product.setNume("Laptop Test");
        product.setPret(new BigDecimal("2500.00"));
        product.setStoc(10);
        product.setCategory(category);

        // Creează un DTO de comandă de test
        orderDTO = new PlaceOrderDTO();
        orderDTO.setNumeClient("Ion Popescu");
        orderDTO.setItems(new ArrayList<>());
    }

    /**
     * Teste pentru scenariul de succes - comanda este plasată corect.
     */
    @Nested
    @DisplayName("Scenarii de Succes")
    class SuccessScenarios {

        /**
         * Testează plasarea unei comenzi cu succes.
         * Verifică că:
         * - Stocul este scăzut corect
         * - Comanda este salvată
         * - Detaliile comenzii sunt corecte
         */
        @Test
        @DisplayName("Plasare comandă reușită - stocul scade corect")
        void placeOrder_Success_StockDecreases() {
            // Arrange
            OrderItemDTO item = new OrderItemDTO(1L, 3);
            orderDTO.getItems().add(item);

            when(productRepository.findById(1L)).thenReturn(Optional.of(product));
            when(productRepository.save(any(Product.class))).thenReturn(product);
            when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> {
                Order order = invocation.getArgument(0);
                order.setId(1L);
                return order;
            });

            // Act
            Order result = orderService.placeOrder(orderDTO);

            // Assert
            assertNotNull(result, "Comanda returnată nu trebuie să fie null");
            assertEquals("Ion Popescu", result.getNumeClient(), "Numele clientului trebuie să fie corect");
            assertEquals(1, result.getOrderDetails().size(), "Comanda trebuie să aibă un detaliu");
            assertEquals(7, product.getStoc(), "Stocul trebuie să scadă de la 10 la 7");

            // Verifică că metodele au fost apelate
            verify(productRepository, times(1)).findById(1L);
            verify(productRepository, times(1)).save(product);
            verify(orderRepository, times(1)).save(any(Order.class));
        }

        /**
         * Testează plasarea unei comenzi cu mai multe produse.
         */
        @Test
        @DisplayName("Plasare comandă cu multiple produse")
        void placeOrder_MultipleProducts_Success() {
            // Arrange
            Product product2 = new Product();
            product2.setId(2L);
            product2.setNume("Mouse Test");
            product2.setPret(new BigDecimal("50.00"));
            product2.setStoc(20);
            product2.setCategory(category);

            OrderItemDTO item1 = new OrderItemDTO(1L, 2);
            OrderItemDTO item2 = new OrderItemDTO(2L, 5);
            orderDTO.getItems().add(item1);
            orderDTO.getItems().add(item2);

            when(productRepository.findById(1L)).thenReturn(Optional.of(product));
            when(productRepository.findById(2L)).thenReturn(Optional.of(product2));
            when(productRepository.save(any(Product.class))).thenAnswer(i -> i.getArgument(0));
            when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> {
                Order order = invocation.getArgument(0);
                order.setId(1L);
                return order;
            });

            // Act
            Order result = orderService.placeOrder(orderDTO);

            // Assert
            assertNotNull(result);
            assertEquals(2, result.getOrderDetails().size(), "Comanda trebuie să aibă 2 detalii");
            assertEquals(8, product.getStoc(), "Stocul produsului 1 trebuie să scadă la 8");
            assertEquals(15, product2.getStoc(), "Stocul produsului 2 trebuie să scadă la 15");

            verify(productRepository, times(2)).save(any(Product.class));
        }

        /**
         * Testează comandarea întregului stoc disponibil.
         */
        @Test
        @DisplayName("Comandare întregului stoc disponibil")
        void placeOrder_ExactStock_Success() {
            // Arrange
            OrderItemDTO item = new OrderItemDTO(1L, 10); // Comandă exact stocul disponibil
            orderDTO.getItems().add(item);

            when(productRepository.findById(1L)).thenReturn(Optional.of(product));
            when(productRepository.save(any(Product.class))).thenReturn(product);
            when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> {
                Order order = invocation.getArgument(0);
                order.setId(1L);
                return order;
            });

            // Act
            Order result = orderService.placeOrder(orderDTO);

            // Assert
            assertNotNull(result);
            assertEquals(0, product.getStoc(), "Stocul trebuie să fie 0 după comandă");
        }
    }

    /**
     * Teste pentru scenariul de eroare - stoc insuficient.
     */
    @Nested
    @DisplayName("Scenarii de Eroare - Stoc Insuficient")
    class InsufficientStockScenarios {

        /**
         * Testează aruncarea excepției când stocul este insuficient.
         */
        @Test
        @DisplayName("Aruncă InsufficientStockException când stocul este insuficient")
        void placeOrder_InsufficientStock_ThrowsException() {
            // Arrange
            OrderItemDTO item = new OrderItemDTO(1L, 15); // Cerere > stoc disponibil (10)
            orderDTO.getItems().add(item);

            when(productRepository.findById(1L)).thenReturn(Optional.of(product));

            // Act & Assert
            InsufficientStockException exception = assertThrows(
                    InsufficientStockException.class,
                    () -> orderService.placeOrder(orderDTO),
                    "Trebuie să arunce InsufficientStockException"
            );

            // Verifică mesajul excepției
            assertTrue(exception.getMessage().contains("Laptop Test"),
                    "Mesajul trebuie să conțină numele produsului");
            assertTrue(exception.getMessage().contains("10"),
                    "Mesajul trebuie să conțină stocul disponibil");
            assertTrue(exception.getMessage().contains("15"),
                    "Mesajul trebuie să conțină cantitatea cerută");

            // Verifică că stocul NU a fost modificat
            assertEquals(10, product.getStoc(), "Stocul nu trebuie să fie modificat în caz de eroare");

            // Verifică că comanda NU a fost salvată
            verify(orderRepository, never()).save(any(Order.class));
        }

        /**
         * Testează cazul când stocul este zero.
         */
        @Test
        @DisplayName("Aruncă excepție când produsul este epuizat")
        void placeOrder_ZeroStock_ThrowsException() {
            // Arrange
            product.setStoc(0);
            OrderItemDTO item = new OrderItemDTO(1L, 1);
            orderDTO.getItems().add(item);

            when(productRepository.findById(1L)).thenReturn(Optional.of(product));

            // Act & Assert
            assertThrows(
                    InsufficientStockException.class,
                    () -> orderService.placeOrder(orderDTO),
                    "Trebuie să arunce excepție pentru produs epuizat"
            );
        }
    }

    /**
     * Teste pentru scenariile de validare.
     */
    @Nested
    @DisplayName("Scenarii de Validare")
    class ValidationScenarios {

        /**
         * Testează validarea cantității negative.
         */
        @Test
        @DisplayName("Aruncă InvalidOrderException pentru cantitate negativă")
        void placeOrder_NegativeQuantity_ThrowsException() {
            // Arrange
            OrderItemDTO item = new OrderItemDTO(1L, -5);
            orderDTO.getItems().add(item);

            // Act & Assert
            InvalidOrderException exception = assertThrows(
                    InvalidOrderException.class,
                    () -> orderService.placeOrder(orderDTO),
                    "Trebuie să arunce InvalidOrderException pentru cantitate negativă"
            );

            assertTrue(exception.getMessage().contains("pozitiv"),
                    "Mesajul trebuie să menționeze că valoarea trebuie să fie pozitivă");
        }

        /**
         * Testează validarea cantității zero.
         */
        @Test
        @DisplayName("Aruncă InvalidOrderException pentru cantitate zero")
        void placeOrder_ZeroQuantity_ThrowsException() {
            // Arrange
            OrderItemDTO item = new OrderItemDTO(1L, 0);
            orderDTO.getItems().add(item);

            // Act & Assert
            assertThrows(
                    InvalidOrderException.class,
                    () -> orderService.placeOrder(orderDTO),
                    "Trebuie să arunce InvalidOrderException pentru cantitate zero"
            );
        }

        /**
         * Testează validarea comenzii fără articole.
         */
        @Test
        @DisplayName("Aruncă InvalidOrderException pentru comandă goală")
        void placeOrder_EmptyOrder_ThrowsException() {
            // Arrange - orderDTO.items este gol

            // Act & Assert
            InvalidOrderException exception = assertThrows(
                    InvalidOrderException.class,
                    () -> orderService.placeOrder(orderDTO),
                    "Trebuie să arunce InvalidOrderException pentru comandă goală"
            );

            assertTrue(exception.getMessage().contains("cel puțin un produs"),
                    "Mesajul trebuie să specifice că e nevoie de cel puțin un produs");
        }

        /**
         * Testează cazul când produsul nu există.
         */
        @Test
        @DisplayName("Aruncă ResourceNotFoundException când produsul nu există")
        void placeOrder_ProductNotFound_ThrowsException() {
            // Arrange
            OrderItemDTO item = new OrderItemDTO(999L, 1);
            orderDTO.getItems().add(item);

            when(productRepository.findById(999L)).thenReturn(Optional.empty());

            // Act & Assert
            assertThrows(
                    ResourceNotFoundException.class,
                    () -> orderService.placeOrder(orderDTO),
                    "Trebuie să arunce ResourceNotFoundException"
            );
        }
    }

    /**
     * Teste pentru metodele auxiliare ale serviciului.
     */
    @Nested
    @DisplayName("Metode Auxiliare")
    class AuxiliaryMethods {

        /**
         * Testează metoda getAllOrders.
         */
        @Test
        @DisplayName("getAllOrders returnează lista de comenzi")
        void getAllOrders_ReturnsList() {
            // Arrange
            List<Order> orders = List.of(new Order(), new Order());
            when(orderRepository.findAllWithDetails()).thenReturn(orders);

            // Act
            List<Order> result = orderService.getAllOrders();

            // Assert
            assertEquals(2, result.size());
            verify(orderRepository, times(1)).findAllWithDetails();
        }

        /**
         * Testează metoda getOrderById cu comandă existentă.
         */
        @Test
        @DisplayName("getOrderById returnează comanda când există")
        void getOrderById_Exists_ReturnsOrder() {
            // Arrange
            Order order = new Order();
            order.setId(1L);
            when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

            // Act
            Order result = orderService.getOrderById(1L);

            // Assert
            assertNotNull(result);
            assertEquals(1L, result.getId());
        }

        /**
         * Testează metoda getOrderById cu comandă inexistentă.
         */
        @Test
        @DisplayName("getOrderById aruncă excepție când comanda nu există")
        void getOrderById_NotExists_ThrowsException() {
            // Arrange
            when(orderRepository.findById(999L)).thenReturn(Optional.empty());

            // Act & Assert
            assertThrows(
                    ResourceNotFoundException.class,
                    () -> orderService.getOrderById(999L)
            );
        }
    }
}
