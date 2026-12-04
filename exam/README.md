# Spring Boot Cognitive Skills Assessment

**Name:** Azharul Islam  
**Student ID:** IT-24031  
**Course Code:** ICT_3107  
**Course Name:** Software Engineering Project Management  

---

### Q1. Framework Basics (Main Class)

**Question:**
```java
package com.example.demo;

public class DemoApplication {
    public static void main(String[] args) {
        SpringApplication.run(DemoApplication.class);
    }
}
```
Find the errors. Why will this app fail to start as a Spring Boot application?

**Answer:**
* **Errors:**
  1. **Missing `@SpringBootApplication` annotation:** Without `@SpringBootApplication` on `DemoApplication`, Spring Boot does not trigger auto-configuration or component scanning, so it runs as a plain Java class and exits immediately instead of starting the embedded web server.
  2. **Missing `args` in `SpringApplication.run()`:** `SpringApplication.run(DemoApplication.class)` omits the `args` parameter, preventing command-line arguments from being passed to the Spring context.
  3. **Missing imports:** `SpringApplication` and `@SpringBootApplication` are not imported.

* **Fixed Code:**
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

### Q2. Annotation: Stereotypes

**Question:**
```java
@Repository
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    public List<Order> findAll() {
        return orderRepository.findAll();
    }
}

public class OrderRepository {
    public List<Order> findAll() { return new ArrayList<>(); }
}
```
Identify the annotation misuse and why `OrderRepository` cannot be injected. How to fix?

**Answer:**
* **Errors:**
  1. **Wrong stereotype on `OrderService`:** `OrderService` is annotated with `@Repository` instead of `@Service`. `@Repository` is meant for the persistence layer (and enables data-access exception translation), whereas `@Service` marks business logic components.
  2. **Missing annotation on `OrderRepository`:** `OrderRepository` has no stereotype annotation (`@Repository` or `@Component`), so Spring component scanning ignores it and never creates a bean for it in the IoC container. As a result, `@Autowired` in `OrderService` fails with `NoSuchBeanDefinitionException`.

* **Fixed Code:**
```java
@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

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

### Q3. Dependency Injection

**Question:**
```java
@Service
public class PaymentService {

    @Autowired
    private PaymentGateway gateway;

    public PaymentService() {
        gateway.init();
    }
}
```
What runtime error occurs, and why? Give TWO ways to fix it (hint: constructor injection, lifecycle callback).

**Answer:**
* **Runtime Error & Cause:**
  * A `NullPointerException` occurs when Spring instantiates `PaymentService`.
  * In Java, the constructor executes *before* Spring performs field injection (`@Autowired`). At the moment `PaymentService()` runs, `gateway` is still `null`, so calling `gateway.init()` throws a `NullPointerException`.

* **Fix 1 — Constructor Injection:**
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

* **Fix 2 — Lifecycle Callback (`@PostConstruct`):**
```java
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

### Q4. Dependency Injection: Ambiguity

**Question:**
```java
public interface Notifier { void send(String msg); }

@Component
public class EmailNotifier implements Notifier {
    public void send(String msg) { /* email */ }
}

@Component
public class SmsNotifier implements Notifier {
    public void send(String msg) { /* sms */ }
}

@Service
public class AlertService {
    private final Notifier notifier;

    public AlertService(Notifier notifier) {
        this.notifier = notifier;
    }
}
```
What exception is thrown at startup? Explain the cause and provide TWO fixes.

**Answer:**
* **Exception & Cause:**
  * `NoUniqueBeanDefinitionException` (wrapped inside `UnsatisfiedDependencyException`) is thrown at startup.
  * Both `EmailNotifier` and `SmsNotifier` implement `Notifier` and are registered as Spring beans via `@Component`. Because two candidate beans match the `Notifier` type in `AlertService`, Spring cannot decide which bean to inject.

* **Fix 1 — Use `@Qualifier`:**
```java
@Service
public class AlertService {
    private final Notifier notifier;

    public AlertService(@Qualifier("emailNotifier") Notifier notifier) {
        this.notifier = notifier;
    }
}
```

* **Fix 2 — Use `@Primary` on the default implementation:**
```java
@Component
@Primary
public class EmailNotifier implements Notifier {
    public void send(String msg) { /* email */ }
}
```

---

### Q5. IoC: Bean Configuration

**Question:**
```java
@Configuration
public class AppConfig {

    @Bean
    public DataSource dataSource() {
        return new HikariDataSource();
    }
}

@Service
public class ReportService {
    public void run() {
        DataSource ds = new AppConfig().dataSource();
        // use ds
    }
}
```
Explain what violates the IoC principle here, and how to correct it. Why might this create multiple instances / bypass the container?

**Answer:**
* **IoC Violation & Cause:**
  * Manually calling `new AppConfig().dataSource()` violates Inversion of Control because `ReportService` instantiates and manages its own dependency instead of letting the Spring container inject it.
  * Instantiating `AppConfig` with `new` creates a plain Java object rather than using Spring's CGLIB-enhanced configuration proxy. Every call to `run()` bypasses the Spring container and constructs a brand new `HikariDataSource` connection pool instead of reusing the singleton bean managed by Spring, causing resource and connection leaks.

* **Fixed Code:**
```java
@Service
public class ReportService {

    private final DataSource ds;

    public ReportService(DataSource ds) {
        this.ds = ds;
    }

    public void run() {
        // use ds
    }
}
```

---

### Q6. JPA: Entity Mapping

**Question:**
```java
@Entity
public class Student {

    private Long id;
    private String name;

    @Column(name = "email")
    private String email

    public Student() {}
}
```
Find AT LEAST THREE errors (syntax and JPA-related). How to fix?

**Answer:**
* **Errors:**
  1. **Syntax error:** Missing semicolon (`;`) at the end of `private String email`.
  2. **Missing `@Id` annotation:** Every JPA `@Entity` must define a primary key field annotated with `@Id` (usually paired with `@GeneratedValue`), otherwise Hibernate throws `AnnotationException: Entity 'Student' has no identifier`.
  3. **Missing getters and setters:** Standard getters and setters are missing, which JPA/Hibernate and serialization libraries (such as Jackson) rely on to access and populate entity properties.

* **Fixed Code:**
```java
@Entity
public class Student {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @Column(name = "email")
    private String email;

    public Student() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
}
```

---

### Q7. JPA: Repository

**Question:**
```java
@Repository
public class StudentRepository extends JpaRepository<Student> {

    List<Student> findByNameAndAge(String name);
}
```
Identify the errors (consider: class vs. interface, generics, derived query method parameters). Rewrite correctly.

**Answer:**
* **Errors:**
  1. **`class` instead of `interface`:** Spring Data JPA repositories must be declared as an `interface` so Spring can generate the proxy implementation at runtime, not a concrete `class`.
  2. **Incomplete generics on `JpaRepository`:** `JpaRepository<T, ID>` requires two type arguments—the entity type and the primary key type (`JpaRepository<Student, Long>`).
  3. **Missing method parameter:** The derived query method `findByNameAndAge` specifies two properties (`Name` and `Age`), so it requires two arguments (`String name, int age`) rather than one. (`@Repository` is also redundant on interfaces extending `JpaRepository`.)

* **Fixed Code:**
```java
public interface StudentRepository extends JpaRepository<Student, Long> {

    List<Student> findByNameAndAge(String name, int age);
}
```

---

### Q8. JDBC

**Question:**
```java
public List<String> getNames(String city) throws SQLException {
    Connection conn = DriverManager.getConnection(url, user, pass);
    Statement stmt = conn.createStatement();
    ResultSet rs = stmt.executeQuery(
        "SELECT name FROM users WHERE city = '" + city + "'");

    List<String> names = new ArrayList<>();
    while (rs.next()) {
        names.add(rs.getString("name"));
    }
    return names;
}
```
Identify TWO major problems (security and resource management). Rewrite using safe practices (or Spring's `JdbcTemplate`).

**Answer:**
* **Problems:**
  1. **SQL Injection Vulnerability (Security):** Concatenating user input `city` directly into the SQL query string allows attackers to inject arbitrary SQL commands (e.g., `' OR '1'='1`).
  2. **Resource Leak (Resource Management):** `Connection`, `Statement`, and `ResultSet` are never closed, causing database connections and cursors to leak and eventually exhaust the connection pool.

* **Fixed Code (Parameterized `PreparedStatement` with `try-with-resources`):**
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

* **Alternative (Using Spring `JdbcTemplate`):**
```java
public List<String> getNames(String city) {
    return jdbcTemplate.queryForList(
        "SELECT name FROM users WHERE city = ?",
        String.class,
        city
    );
}
```

---

### Q9. REST API: Controller

**Question:**
```java
@Controller
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserService userService;

    @GetMapping("/{id}")
    public User getUser(Long id) {
        return userService.findById(id);
    }

    @PostMapping
    public User create(User user) {
        return userService.save(user);
    }
}
```
Find the errors. Why will `GET /api/users/5` and `POST /api/users` (JSON body) not behave as expected?

**Answer:**
* **Errors:**
  1. **`@Controller` instead of `@RestController`:** `@Controller` assumes handler methods return a view template name unless annotated with `@ResponseBody`. Returning a `User` object causes Spring MVC to look for a view named `api/users/...` and fail instead of serializing `User` to JSON.
  2. **Missing `@PathVariable` in `getUser`:** Without `@PathVariable Long id`, Spring does not extract `{id}` from `/api/users/5`. Instead, it looks for a query parameter named `id`, passing `null` into `findById(null)`.
  3. **Missing `@RequestBody` in `create`:** Without `@RequestBody User user`, Spring attempts to bind form/query parameters rather than deserializing the incoming JSON payload, resulting in a `User` object with `null` fields.

* **Fixed Code:**
```java
@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserService userService;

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

### Q10. REST API: HTTP Semantics and Error Handling

**Question:**
```java
@RestController
@RequestMapping("/api/products")
public class ProductController {

    @Autowired
    private ProductRepository repo;

    @GetMapping("/{id}")
    public Product get(@PathVariable Long id) {
        return repo.findById(id).get();
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable Long id) {
        repo.deleteById(id);
        return "deleted";
    }
}
```
Identify THREE design/code problems (hint: `Optional` handling, HTTP method/URI convention, response status codes). Rewrite properly.

**Answer:**
* **Problems:**
  1. **Unsafe `Optional.get()`:** Calling `repo.findById(id).get()` without checking if a value is present throws `NoSuchElementException` (causing an unhandled `500 Internal Server Error`) when the ID does not exist instead of returning `404 Not Found`.
  2. **Non-RESTful HTTP method and URI:** Using `@PostMapping("/delete/{id}")` places a verb (`delete`) in the URI path and uses `POST` instead of the standard HTTP `DELETE` method (`@DeleteMapping("/{id}")`) on the resource URI.
  3. **Improper HTTP response status codes:** Returning raw objects/strings always yields `200 OK` instead of proper semantic status codes (`404 Not Found` when a product does not exist, and `204 No Content` upon successful deletion).

* **Fixed Code:**
```java
@RestController
@RequestMapping("/api/products")
public class ProductController {

    @Autowired
    private ProductRepository repo;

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