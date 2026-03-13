# Sistem de Gestiune Magazin Online

Aplicație web Spring Boot pentru gestionarea inventarului și comenzilor unui magazin.

**Tehnologii:** Java 21, Spring Boot 3.2.1, Spring Data JPA, H2 Database, Thymeleaf, JUnit 5

---

## 1. Implementarea Claselor

**Locație:** `src/main/java/com/proiect/magazin/`

### Pachete și Organizare

| Pachet | Rol | Clase |
|--------|-----|-------|
| `model/` | Entități JPA (tabele BD) | Category, Product, Order, OrderDetail |
| `repository/` | Acces date (CRUD) | CategoryRepository, ProductRepository, OrderRepository |
| `service/` | Logica de business | CategoryService, ProductService, **OrderService** |
| `controller/` | Endpoint-uri web | MainController |
| `dto/` | Transfer date | PlaceOrderDTO, OrderItemDTO, ProductDTO |
| `exception/` | Excepții custom | InsufficientStockException, InvalidOrderException |

### Relații între Entități (Baza de Date)

```
Category (1) ──────> (N) Product (1) ──────> (N) OrderDetail (N) <────── (1) Order
```

- **Category → Product**: O categorie are mai multe produse (`@OneToMany`)
- **Order → OrderDetail**: O comandă are mai multe linii (`@OneToMany`)
- **Product → OrderDetail**: Un produs apare în mai multe comenzi (`@ManyToOne`)

---

## 2. Facilități Implementate

### Facilitatea 1: Plasare Comandă cu Validare Stoc

**Fișier:** `src/main/java/com/proiect/magazin/service/OrderService.java`

**Ce face:** Plasează o comandă nouă, validează stocul și actualizează inventarul.

**Metoda principală:** `placeOrder(PlaceOrderDTO dto)`

**Flux:**
1. Validează că comanda conține produse → altfel `InvalidOrderException`
2. Pentru fiecare produs verifică existența → altfel `ResourceNotFoundException`
3. Verifică stocul disponibil → altfel `InsufficientStockException`
4. Creează Order și OrderDetail
5. Scade cantitatea din stoc
6. Salvează în baza de date (tranzacție atomică)

---

### Facilitatea 2: Gestionare Excepții Custom

**Fișiere:**
- `src/main/java/com/proiect/magazin/exception/InsufficientStockException.java`
- `src/main/java/com/proiect/magazin/exception/InvalidOrderException.java`
- `src/main/java/com/proiect/magazin/exception/GlobalExceptionHandler.java`

**Ce face:** Tratează erorile și afișează mesaje clare utilizatorului.

**Tipuri de excepții:**
- `InsufficientStockException` - când stocul este insuficient
- `InvalidOrderException` - când comanda nu are produse
- `ResourceNotFoundException` - când produsul nu există

---

### Facilitatea 3: Vizualizare Raport Stoc

**Fișier:** `src/main/java/com/proiect/magazin/service/ProductService.java`

**Ce face:** Returnează lista produselor cu informații despre stoc și categorie.

**Metoda:** `getAllProductsAsDTO()` - transformă entitățile în DTO-uri pentru afișare.

---

## 3. Teste Unitare

**Fișier:** `src/test/java/com/proiect/magazin/service/OrderServiceTest.java`

### Scenarii de Test pentru Facilitatea 1 (Plasare Comandă)

| Test | Scenariu | Ce verifică |
|------|----------|-------------|
| `placeOrder_Success_SingleProduct` | Comandă validă cu 1 produs | Comanda se salvează, stocul scade |
| `placeOrder_Success_MultipleProducts` | Comandă cu 2+ produse | Toate produsele procesate corect |
| `placeOrder_Success_StockUpdatedCorrectly` | Verificare stoc | Stocul scade exact cu cantitatea comandată |

### Scenarii de Test pentru Facilitatea 2 (Excepții)

| Test | Scenariu | Ce verifică |
|------|----------|-------------|
| `placeOrder_ThrowsException_WhenStockInsufficient` | Stoc insuficient | Aruncă `InsufficientStockException` |
| `placeOrder_ThrowsException_WhenProductNotFound` | Produs inexistent | Aruncă `ResourceNotFoundException` |
| `placeOrder_ThrowsException_WhenNoItems` | Comandă goală | Aruncă `InvalidOrderException` |

### Scenarii de Test pentru Facilitatea 3 (Metode Auxiliare)

| Test | Scenariu | Ce verifică |
|------|----------|-------------|
| `getAllOrders_ReturnsAllOrders` | Listare comenzi | Returnează toate comenzile |
| `getOrderById_ReturnsOrder` | Găsire comandă | Returnează comanda corectă |
| `getOrderById_ThrowsException_WhenNotFound` | Comandă inexistentă | Aruncă excepție |

**Rulare teste:**
```bash
mvn test
```

---

## 4. JavaDoc

Toate clasele și metodele principale sunt documentate cu JavaDoc.

**Exemplu din OrderService.java:**
```java
/**
 * Plasează o comandă nouă în sistem.
 * Validează stocul disponibil și actualizează inventarul.
 *
 * @param placeOrderDTO DTO cu datele comenzii
 * @return Comanda salvată
 * @throws InvalidOrderException dacă comanda nu conține produse
 * @throws ResourceNotFoundException dacă un produs nu există
 * @throws InsufficientStockException dacă stocul este insuficient
 */
@Transactional
public Order placeOrder(PlaceOrderDTO placeOrderDTO) { ... }
```

**Generare JavaDoc:**
```bash
mvn javadoc:javadoc
```
Rezultatul se găsește în `target/site/apidocs/`


## 5. Baza de Date și Interfață Grafică

### Baza de Date H2

**Configurare:** `src/main/resources/application.properties`

**Tabele create automat:**
- `category` - categorii produse
- `product` - produse (FK → category)
- `orders` - comenzi
- `order_detail` - detalii comandă (FK → orders, FK → product)

**Accesare consolă H2:** http://localhost:8081/h2-console
- JDBC URL: `jdbc:h2:mem:magazindb`
- User: `sa`, Password: *(gol)*

### Interfață Web (Thymeleaf)

**Fișiere:** `src/main/resources/templates/`

| Pagină | URL | Funcție |
|--------|-----|---------|
| index.html | `/` | Lista produse |
| order-form.html | `/comanda` | Formular comandă |
| succes.html | `/succes` | Confirmare |
| comenzi.html | `/comenzi` | Istoric comenzi |
| raport.html | `/raport` | Raport stoc |


## 6. Rulare Aplicație

```bash
cd /home/paul/ProiectJavaP3
mvn spring-boot:run
```

Accesează: **http://localhost:8081**

---

## 7. Descrierea Problemei Abordate

### Context

Un magazin online are nevoie de un sistem pentru a gestiona inventarul de produse și comenzile clienților. Problema principală este **sincronizarea stocului** - când un client plasează o comandă, stocul trebuie actualizat automat și trebuie prevenite comenzile care depășesc stocul disponibil.

### Probleme Rezolvate

1. **Gestiunea inventarului** - evidența produselor organizate pe categorii cu stoc în timp real
2. **Procesarea comenzilor** - validarea și înregistrarea comenzilor cu actualizare automată a stocului
3. **Prevenirea erorilor** - blocarea comenzilor când stocul este insuficient
4. **Vizibilitate** - rapoarte pentru monitorizarea stocului disponibil

---

## 8. Cazuri de Utilizare (Use Cases)

### UC1: Vizualizare Produse
- **Actor:** Client
- **Descriere:** Clientul accesează pagina principală și vede lista produselor disponibile cu preț și stoc
- **Pagină:** `index.html` → URL: `/`

### UC2: Plasare Comandă
- **Actor:** Client
- **Descriere:** Clientul selectează produse, introduce cantități și numele, apoi trimite comanda
- **Pagină:** `order-form.html` → URL: `/comanda`
- **Validări:** Stoc suficient, cantități > 0, nume client obligatoriu

### UC3: Vizualizare Confirmare
- **Actor:** Client
- **Descriere:** După plasarea cu succes, clientul vede confirmarea comenzii
- **Pagină:** `succes.html` → URL: `/succes`

### UC4: Vizualizare Istoric Comenzi
- **Actor:** Administrator
- **Descriere:** Vizualizarea tuturor comenzilor plasate cu detalii
- **Pagină:** `comenzi.html` → URL: `/comenzi`

### UC5: Vizualizare Raport Stoc
- **Actor:** Administrator
- **Descriere:** Monitorizarea stocului curent pentru toate produsele
- **Pagină:** `raport.html` → URL: `/raport`

---

## 9. Diagrama Claselor (UML)

```
┌─────────────────┐       ┌─────────────────┐
│    Category     │       │   ProductDTO    │
├─────────────────┤       ├─────────────────┤
│ - id: Long      │       │ - id: Long      │
│ - nume: String  │       │ - nume: String  │
└────────┬────────┘       │ - pret: Double  │
         │ 1              │ - stoc: Integer │
         │                │ - categorie: Str│
         ▼ N              └─────────────────┘
┌─────────────────┐
│    Product      │       ┌─────────────────┐
├─────────────────┤       │  PlaceOrderDTO  │
│ - id: Long      │       ├─────────────────┤
│ - nume: String  │       │ - numeClient    │
│ - pret: Double  │       │ - items: List   │
│ - stoc: Integer │       └─────────────────┘
│ - category: Cat │
└────────┬────────┘       ┌─────────────────┐
         │ 1              │  OrderItemDTO   │
         │                ├─────────────────┤
         ▼ N              │ - productId     │
┌─────────────────┐       │ - cantitate     │
│  OrderDetail    │       └─────────────────┘
├─────────────────┤
│ - id: Long      │
│ - cantitate: Int│
│ - product: Prod │◄──────┐
│ - order: Order  │       │
└────────┬────────┘       │
         │ N              │
         │                │
         ▼ 1              │
┌─────────────────┐       │
│     Order       │       │
├─────────────────┤       │
│ - id: Long      │       │
│ - numeClient    │       │
│ - dataComanda   │       │
│ - orderDetails  │───────┘
└─────────────────┘
```

### Relații între Clase

| Clasă Sursă | Relație | Clasă Destinație | Descriere |
|-------------|---------|------------------|-----------|
| Category | 1:N | Product | O categorie conține N produse |
| Product | N:1 | Category | Un produs aparține unei categorii |
| Order | 1:N | OrderDetail | O comandă are N linii de detaliu |
| OrderDetail | N:1 | Order | O linie aparține unei comenzi |
| OrderDetail | N:1 | Product | O linie referă un produs |
| Product | 1:N | OrderDetail | Un produs apare în N comenzi |

---

## 10. Diagrama Bazei de Date (ERD)

```
┌──────────────────┐
│    CATEGORY      │
├──────────────────┤
│ * id (PK)        │
│   nume           │
└────────┬─────────┘
         │
         │ 1:N
         ▼
┌──────────────────┐
│    PRODUCT       │
├──────────────────┤
│ * id (PK)        │
│   nume           │
│   pret           │
│   stoc           │
│   category_id(FK)│────────► CATEGORY.id
└────────┬─────────┘
         │
         │ 1:N
         ▼
┌──────────────────┐         ┌──────────────────┐
│  ORDER_DETAIL    │         │     ORDERS       │
├──────────────────┤         ├──────────────────┤
│ * id (PK)        │         │ * id (PK)        │
│   cantitate      │         │   nume_client    │
│   product_id(FK) │────┐    │   data_comanda   │
│   order_id (FK)  │────┼───►└──────────────────┘
└──────────────────┘    │
                        │
                        └───► PRODUCT.id
```


