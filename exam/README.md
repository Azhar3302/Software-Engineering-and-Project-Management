# Spring Boot Cognitive Skills Assessment — Solutions

---

## Q1. Framework Basics (Main Class)

### Errors Identified
1. **Missing `@SpringBootApplication` annotation:** The main class lacks `@SpringBootApplication` (which combines `@Configuration`, `@EnableAutoConfiguration`, and `@ComponentScan`). Without it, Spring Boot will not trigger auto-configuration or scan for components/beans in the package.
2. **Missing `args` parameter in `SpringApplication.run(...)`:** While `SpringApplication.run(Class<?>, String...)` technically compiles without `args` due to varargs, omitting `args` prevents command-line arguments from being passed into the Spring `Environment`.
3. **Missing imports:** `org.springframework.boot.SpringApplication` and `org.springframework.boot.autoconfigure.SpringBootApplication` are not imported.

### How to Fix
Annotate the class with `@SpringBootApplication` and pass `args` to `SpringApplication.run()`:

```java
package com.example.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class DemoApplication {
    public static void main(String[] args) {
        SpringApplication.run(DemoApplication.class, args);
    }
}
```

---

## Q2. Annotation: Stereotypes

### Errors Identified
1. **Misuse of `@Repository` on `OrderService`:** `OrderService` is a business/service-layer class and should be annotated with `@Service` rather than `@Repository` (which is intended for persistence/DAO classes and enables persistence exception translation).
2. **Missing stereotype annotation on `OrderRepository`:** `OrderRepository` has no Spring stereotype annotation (`@Repository` or `@Component`), so Spring's component scan does not register it as a bean in the ApplicationContext. Consequently, injecting it into `OrderService` fails at startup with a `NoSuchBeanDefinitionException`.

### How to Fix
Use `@Service` on `OrderService` and `@Repository` on `OrderRepository` (and prefer constructor injection over field injection):

```java
@Service
public class OrderService {

    private final OrderRepository orderRepository;

    public OrderService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    public List<Order> findAll() {
        return orderRepository.findAll();
    }
}

@Repository
public class OrderRepository {
    public List<Order> findAll() { 
        return new ArrayList<>(); 
    }
}
```

---

## Q3. Dependency Injection

### Runtime Error & Cause
* **Error:** `NullPointerException` (wrapped inside `BeanCreationException` during application startup).
* **Cause:** In Java, a class's constructor runs **before** Spring performs field injection (`@Autowired`). When `PaymentService()` executes `gateway.init()`, the `gateway` field is still `null`.

### Two Ways to Fix

#### Fix 1: Constructor Injection (Recommended)
Spring injects the dependency directly into the constructor parameters before the constructor body executes:

```java
@Service
public class PaymentService {

    private final PaymentGateway gateway;

    public PaymentService(PaymentGateway gateway) {
        this.gateway = gateway;
        this.gateway.init();
    }
}
```

#### Fix 2: Lifecycle Callback (`@PostConstruct`)
Keep field injection (or setter injection) and move the initialization logic to a method annotated with `@PostConstruct`, which Spring executes *after* all dependencies have been injected:

```java
import jakarta.annotation.PostConstruct;

@Service
public class PaymentService {

    @Autowired
    private PaymentGateway gateway;

    @PostConstruct
    public void initGateway() {
        gateway.init();
    }
}
```

---

## Q4. Dependency Injection: Ambiguity

### Startup Exception & Cause
* **Exception:** `NoUniqueBeanDefinitionException` (wrapped in `UnsatisfiedDependencyException`).
* **Cause:** Both `EmailNotifier` and `SmsNotifier` implement `Notifier` and are registered as Spring beans (`@Component`). When Spring tries to autowire `Notifier` by type into `AlertService`, it finds two matching candidates and cannot decide which one to inject.

### Two Ways to Fix

#### Fix 1: Use `@Qualifier` to specify the exact bean name
```java
@Service
public class AlertService {
    private final Notifier notifier;

    public AlertService(@Qualifier("emailNotifier") Notifier notifier) {
        this.notifier = notifier;
    }
}
```

#### Fix 2: Mark one implementation as `@Primary`
```java
@Component
@Primary
public class EmailNotifier implements Notifier {
    public void send(String msg) { /* email */ }
}
```
*(Alternatively, naming the constructor parameter `emailNotifier` or `smsNotifier` also resolves ambiguity via parameter name matching.)*

---

## Q5. IoC: Bean Configuration

### Violation & Explanation
* **IoC Violation:** `ReportService` manually instantiates `AppConfig` using `new AppConfig().dataSource()` instead of letting the Spring IoC container manage and inject the `DataSource` bean.
* **Why it bypasses the container / creates multiple instances:**
  * `@Bean` methods only enforce singleton scope when invoked through Spring's CGLIB-enhanced configuration proxy managed by the ApplicationContext.
  * Calling `new AppConfig().dataSource()` directly invokes a plain Java method outside Spring's lifecycle, bypassing dependency injection, AOP proxies, lifecycle callbacks, and singleton caching—creating a brand-new `HikariDataSource` (and new connection pool) on every call to `run()`.

### How to Fix
Inject the container-managed `DataSource` bean directly into `ReportService`:

```java
@Service
public class ReportService {

    private final DataSource dataSource;

    public ReportService(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public void run() {
        // use this.dataSource
    }
}
```

---

## Q6. JPA: Entity Mapping

### Errors Identified
1. **Syntax Error (Missing Semicolon):** `private String email` is missing a trailing semicolon (`;`).
2. **Missing Primary Key (`@Id`):** Every JPA `@Entity` must define a primary key field annotated with `@Id` (usually paired with `@GeneratedValue`). Without `@Id`, JPA throws an `AnnotationException` ("No identifier specified for entity").
3. **Missing Getters/Setters (and/or `@GeneratedValue`):** Without getters and setters, JPA providers (depending on access strategy) and JSON serializers (like Jackson) cannot read or populate entity properties properly. Additionally, `id` lacks `@GeneratedValue(strategy = GenerationType.IDENTITY)` for automatic key generation.

### How to Fix
```java
import jakarta.persistence.*;

@Entity
public class Student {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @Column(name = "email")
    private String email;

    public Student() {}

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
}
```

---

## Q7. JPA: Repository

### Errors Identified
1. **`class` instead of `interface`:** Spring Data JPA repositories must be declared as `interface`s so Spring Data can dynamically generate the proxy implementation at runtime.
2. **Incorrect Generics on `JpaRepository`:** `JpaRepository<T, ID>` requires **two** type parameters: the entity type (`Student`) and its primary key type (`Long`). Only one (`<Student>`) was provided.
3. **Mismatched Derived Query Parameters:** The method `findByNameAndAge` specifies two conditions (`Name` and `Age`), so it requires **two** parameters (`String name, Integer age`), not just `String name`.
4. **Redundant `@Repository` annotation:** Interfaces extending `JpaRepository` are automatically detected and registered as beans by Spring Data JPA, making `@Repository` unnecessary (though harmless if valid).

### How to Fix
```java
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface StudentRepository extends JpaRepository<Student, Long> {

    List<Student> findByNameAndAge(String name, Integer age);
}
```

---

## Q8. JDBC

### Two Major Problems
1. **Security Vulnerability (SQL Injection):** Concatenating user input directly into the SQL string (`"... WHERE city = '" + city + "'"`) allows attackers to inject arbitrary SQL commands (e.g., `' OR '1'='1`).
2. **Resource Leaks:** `Connection`, `Statement`, and `ResultSet` are never closed in a `finally` block or a `try-with-resources` statement. This exhausts database connections and memory under load.

### How to Fix

#### Option 1: Safe Raw JDBC (`PreparedStatement` + `try-with-resources`)
```java
public List<String> getNames(String city) throws SQLException {
    String sql = "SELECT name FROM users WHERE city = ?";
    List<String> names = new ArrayList<>();

    try (Connection conn = DriverManager.getConnection(url, user, pass);
         PreparedStatement pstmt = conn.prepareStatement(sql)) {

        pstmt.setString(1, city);

        try (ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                names.add(rs.getString("name"));
            }
        }
    }
    return names;
}
```

#### Option 2: Using Spring's `JdbcTemplate` (Recommended in Spring Boot)
`JdbcTemplate` automatically handles parameterized queries and closes all JDBC resources:

```java
@Repository
public class UserDao {

    private final JdbcTemplate jdbcTemplate;

    public UserDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<String> getNames(String city) {
        String sql = "SELECT name FROM users WHERE city = ?";
        return jdbcTemplate.queryForList(sql, String.class, city);
    }
}
```

---

## Q9. REST API: Controller

### Errors Identified
1. **`@Controller` instead of `@RestController`:** `@Controller` expects methods to return view names (e.g., Thymeleaf/JSP templates) unless annotated with `@ResponseBody`. Returning `User` objects without `@ResponseBody` causes Spring MVC to look for a view named after the request path, resulting in a `404` or `Circular view path` error instead of serializing JSON.
2. **Missing `@PathVariable` on `getUser(Long id)`:** Without `@PathVariable`, Spring treats `id` as a query parameter (`?id=5`) rather than extracting `5` from `/api/users/5`, so `id` will be `null`.
3. **Missing `@RequestBody` on `create(User user)`:** Without `@RequestBody`, Spring attempts to bind form/query parameters to `User` instead of deserializing the incoming JSON request body, leaving all fields on `user` as `null`.

### How to Fix
```java
@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/{id}")
    public User getUser(@PathVariable Long id) {
        return userService.findById(id);
    }

    @PostMapping
    public User create(@RequestBody User user) {
        return userService.save(user);
    }
}
```

---

## Q10. REST API: HTTP Semantics and Error Handling

### Three Design / Code Problems
1. **Unsafe `.get()` on `Optional`:** Calling `repo.findById(id).get()` throws an unhandled `NoSuchElementException` (resulting in an HTTP `500 Internal Server Error`) if the product does not exist, instead of returning an HTTP `404 Not Found`.
2. **Improper HTTP Method & Verb-Based URI for Deletion:** Using `@PostMapping("/delete/{id}")` violates RESTful conventions. Deletion should use the HTTP `DELETE` method (`@DeleteMapping("/{id}")`) on the resource URI rather than embedding an action verb (`/delete`) in the URL.
3. **Inappropriate HTTP Response Status Codes & Payloads:**
   * `GET` does not return `404 Not Found` when missing.
   * `DELETE` returns HTTP `200 OK` with a plain string `"deleted"` instead of the standard `204 No Content` (or `404 Not Found` if the ID does not exist).

### How to Fix
```java
@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductRepository repo;

    public ProductController(ProductRepository repo) {
        this.repo = repo;
    }

    @GetMapping("/{id}")
    public ResponseEntity<Product> get(@PathVariable Long id) {
        return repo.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!repo.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        repo.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
```