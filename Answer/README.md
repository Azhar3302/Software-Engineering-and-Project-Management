# ICT-3107: Software Engineering and Project Management — Final Exam Solutions (2026)

---

### Question 1(a) [2 Marks]
**Question:** Define software design. Distinguish between architectural design and detailed design with an example.

**Answer:**
* **Software Design:** The software engineering phase that translates functional and non-functional requirements into an actionable structural and behavioral blueprint (architecture, components, interfaces, data models, and algorithms) to guide implementation.

| Basis | Architectural Design | Detailed Design |
| :--- | :--- | :--- |
| **Scope & Focus** | High-level system structure: decomposes the system into major subsystems/modules, defines their responsibilities, and specifies inter-module communication. | Low-level internals: specifies internal logic, data structures, class attributes/methods, and step-by-step algorithms within a module. |
| **Example** | Separating an e-commerce system into an API Gateway, User Service, Order Service, and MySQL database. | Designing the `calculateDiscount()` algorithm and exact table column constraints inside `OrderService`. |

---

### Question 1(b) [2 Marks]
**Question:** List the types of coupling from highest to lowest. Explain why high cohesion and low coupling are desirable.

**Answer:**
* **Types of Coupling (Highest/Worst to Lowest/Best):**
  1. Content Coupling
  2. Common Coupling
  3. External Coupling
  4. Control Coupling
  5. Stamp (Data-Structured) Coupling
  6. Data Coupling
  7. Message Coupling

* **Why High Cohesion and Low Coupling are Desirable:**
  * **Easy Maintenance:** High cohesion keeps a module focused on a single responsibility, while low coupling minimizes external dependencies, isolating bug fixes and requirement changes.
  * **Reusability & Testability:** Self-contained, loosely coupled modules can be unit-tested independently and reused across projects without dragging along unrelated dependencies.

---

### Question 1(c) [2 Marks]
**Question:** Define abstraction and information hiding. How does information hiding reduce the ripple effect of changes?

**Answer:**
* **Abstraction:** Focusing on the essential external characteristics and behavior of an entity while suppressing irrelevant implementation details (e.g., an interface declaring `sort()` without exposing the underlying sorting algorithm).
* **Information Hiding:** Encapsulating volatile design decisions and internal data behind a stable public interface so external modules cannot access or depend on them directly (e.g., declaring fields `private`).
* **Reducing the Ripple Effect:** Because external callers depend only on public method signatures, changing internal data structures or algorithms does not break callers, preventing errors from propagating across dependent modules.

---

### Question 2 [8 Marks]
**Question:** Explain any FOUR of the following architectural styles: Layered, Client-Server, Model-View-Controller (MVC), Pipes and Filters, Event-driven, Blackboard/Repository. For each, describe its main components, how they interact, and give one suitable application example.

**Answer:**

#### 1. Layered Architecture
* **Main Components:** Horizontal tiers arranged hierarchically—typically Presentation (UI), Business Logic, Persistence (Data Access), and Database layers.
* **Interaction:** Strictly top-down between adjacent layers via defined interfaces; each layer provides services to the layer directly above it and consumes services from the layer directly below it.
* **Application Example:** Enterprise web applications (e.g., a university student portal).

#### 2. Client-Server Architecture
* **Main Components:** Centralized **Servers** (hosting shared data, resources, or services) and distributed **Clients** (user-facing nodes requesting services).
* **Interaction:** Follows a request-response model over a network protocol; clients initiate requests, and servers process business rules and return responses.
* **Application Example:** Email systems (SMTP/IMAP mail servers with desktop/mobile mail clients).

#### 3. Model-View-Controller (MVC)
* **Main Components:** **Model** (application data and business state), **View** (UI presentation), and **Controller** (user input handler).
* **Interaction:** User input goes to the Controller, which updates the Model; the View renders the updated state from the Model.
* **Application Example:** Interactive web applications built with Spring MVC or Django.

#### 4. Pipes and Filters
* **Main Components:** Independent stateless **Filters** (data transformers) connected by unidirectional **Pipes** (data streams/buffers) bounded by a Data Source and Data Sink.
* **Interaction:** Each filter reads a stream from its incoming pipe, transforms it incrementally without sharing state, and pushes the output onto its outgoing pipe.
* **Application Example:** Compilers (lexical analysis $\rightarrow$ parsing $\rightarrow$ code generation) or Unix shell command pipelines.

---

### Question 3(a) [1 Mark]
**Question:** Calculate CBO (Coupling Between Object classes) of `Library`.

**Answer:**
* External domain/infrastructure classes referenced by `Library`: `Member` (`m.sendMail()`) and `Database` (`db.save()`).
* $\text{CBO} = \mathbf{2}$

---

### Question 3(b) [2 Marks]
**Question:** Calculate $\text{LCOM} = |P| - |Q|$ by listing all method pairs.

**Answer:**
* **Method attribute usage:**
  * `addBook()` $\rightarrow$ `{bookCount, db}`
  * `getBookCount()` $\rightarrow$ `{bookCount}`
  * `calcFine()` $\rightarrow$ `{fine}`
  * `getFine()` $\rightarrow$ `{fine}`
  * `notifyMember()` $\rightarrow$ `{m}`
* **Total pairs** $= \binom{5}{2} = 10$:
  * **Pairs sharing attributes ($Q$):**
    1. `(addBook, getBookCount)` $\rightarrow$ `{bookCount}`
    2. `(calcFine, getFine)` $\rightarrow$ `{fine}`
    * $|Q| = 2$
  * **Disjoint pairs ($P$):**
    1. `(addBook, calcFine)`
    2. `(addBook, getFine)`
    3. `(addBook, notifyMember)`
    4. `(getBookCount, calcFine)`
    5. `(getBookCount, getFine)`
    6. `(getBookCount, notifyMember)`
    7. `(calcFine, notifyMember)`
    8. `(getFine, notifyMember)`
    * $|P| = 8$
* $\text{LCOM} = |P| - |Q| = 8 - 2 = \mathbf{6}$

---

### Question 3(c) [2 Marks]
**Question:** Calculate $\text{LCOM2} = 1 - \frac{\sum \mu(A_j)}{m \cdot a}$, showing $m$, $a$ and the usage count of each attribute.

**Answer:**
* Number of methods, $m = 5$
* Number of attributes, $a = 4$
* Attribute usage counts:
  * $\mu(\text{bookCount}) = 2$
  * $\mu(\text{fine}) = 2$
  * $\mu(\text{m}) = 1$
  * $\mu(\text{db}) = 1$
  * $\sum \mu(A_j) = 2 + 2 + 1 + 1 = 6$
* $\text{LCOM2} = 1 - \frac{6}{5 \times 4} = 1 - \frac{6}{20} = 1 - 0.30 = \mathbf{0.70}$

---

### Question 3(d) [2 Marks]
**Question:** Calculate WMC using McCabe complexity (number of conditions + 1) for each method.

**Answer:**
* `addBook()`: $0 + 1 = 1$
* `getBookCount()`: $0 + 1 = 1$
* `calcFine(int days)`: $1 \text{ (`days > 14`)} + 1 = 2$
* `getFine()`: $0 + 1 = 1$
* `notifyMember()`: $1 \text{ (`m != null`)} + 1 = 2$
* $\text{WMC} = 1 + 1 + 2 + 1 + 2 = \mathbf{7}$

---

### Question 3(e) [1 Mark]
**Question:** Calculate RFC (Response For a Class) of `Library`.

**Answer:**
* Local methods ($|M|$) $= 5$: `{addBook(), getBookCount(), calcFine(int), getFine(), notifyMember()}`
* External methods called ($|R|$) $= 2$: `{db.save(), m.sendMail()}`
* $\text{RFC} = |M| + |R| = 5 + 2 = \mathbf{7}$

---

### Question 3(f) [2 Marks]
**Question:** Based on your results, comment on the cohesion of the class and suggest one refactoring to improve it.

**Answer:**
* **Cohesion Comment:** `Library` exhibits **low cohesion** ($\text{LCOM} = 6$, $\text{LCOM2} = 0.70$) because it bundles three unrelated responsibilities (book count/DB persistence, fine calculation, and member notification) with disjoint attribute groups.
* **Suggested Refactoring (Extract Class):** Move `fine`, `calcFine()`, and `getFine()` into a separate `FineCalculator` class, and move `notifyMember()` into a `NotificationService` class.

---

### Question 4(a) [2 Marks]
**Question:** Identify the most suitable GoF pattern and justify your choice.

**Answer:**
* **Pattern:** **Observer Pattern** (Behavioral GoF pattern).
* **Justification:** It establishes a one-to-many dependency so that when `StockMarket` changes state, all registered clients are notified automatically, while allowing new observers to attach and detach dynamically at runtime without modifying `StockMarket`.

---

### Question 4(b) [4 Marks]
**Question:** Write a Java skeleton (interface(s), one concrete subject, two concrete observers/clients, with attach/detach/notify methods). Name each class according to its role in the pattern.

**Answer:**
```java
import java.util.ArrayList;
import java.util.List;

// Subject Interface
interface Subject {
    void attach(Observer o);
    void detach(Observer o);
    void notifyObservers();
}

// Observer Interface
interface Observer {
    void update(String symbol, double price);
}

// Concrete Subject
class StockMarket implements Subject {
    private List<Observer> observers = new ArrayList<>();
    private String symbol;
    private double price;

    @Override
    public void attach(Observer o) {
        observers.add(o);
    }

    @Override
    public void detach(Observer o) {
        observers.remove(o);
    }

    @Override
    public void notifyObservers() {
        for (Observer o : observers) {
            o.update(symbol, price);
        }
    }

    public void setPrice(String symbol, double price) {
        this.symbol = symbol;
        this.price = price;
        notifyObservers();
    }
}

// Concrete Observer 1
class MobileAppObserver implements Observer {
    @Override
    public void update(String symbol, double price) {
        System.out.println("Mobile App Alert: " + symbol + " = $" + price);
    }
}

// Concrete Observer 2
class WebDashboardObserver implements Observer {
    @Override
    public void update(String symbol, double price) {
        System.out.println("Web Dashboard Update: " + symbol + " = $" + price);
    }
}
```

---

### Question 4(c) [2 Marks]
**Question:** State two benefits and one liability of applying this pattern here.

**Answer:**
* **Benefits:**
  1. **Open/Closed Principle:** New client types can be added at runtime without modifying `StockMarket`.
  2. **Loose Coupling:** `StockMarket` communicates with clients solely through the abstract `Observer` interface.
* **Liability:**
  * **Performance Bottleneck / Synchronous Blocking:** Notifying many observers sequentially (especially slow ones like an SMS gateway) can delay price updates.

---

### Question 5(a) [3 Marks]
**Question:** Compare Page Controller and Front Controller. Which is more appropriate for this system? Justify.

**Answer:**
* **Comparison:**
  * **Page Controller:** Uses a dedicated controller object per web page/URL; cross-cutting logic (authentication, logging) must be duplicated or manually wired into every controller.
  * **Front Controller:** Uses a single centralized entry-point controller to intercept all requests, execute common pre/post-processing, and dispatch to specific handlers.
* **Choice & Justification:** **Front Controller** is more appropriate because the online shopping system has many pages, three distinct user roles (customers, sellers, admins), and shared logic (authentication and logging) that can be enforced centrally in one pipeline without code duplication.

---

### Question 5(b) [3 Marks]
**Question:** Compare Single Table, Class Table and Concrete Table Inheritance for mapping the `Product` hierarchy to a database. Recommend one with justification.

**Answer:**

| Strategy | Structure | Trade-off |
| :--- | :--- | :--- |
| **Single Table Inheritance** | One `product` table with a `type` discriminator column and columns for all subclasses. | Fast queries (no joins), but wastes space with `NULL`s and prevents `NOT NULL` constraints on subclass fields. |
| **Class Table Inheritance** | One base `product` table for shared fields + separate `physical_product` and `digital_product` tables joined via foreign keys. | Normalized schema enforcing `NOT NULL` constraints on subclass fields; requires `JOIN`s for full subclass retrieval. |
| **Concrete Table Inheritance** | Two independent tables duplicating all base `Product` fields in each. | Fast single-type queries, but polymorphic queries require expensive `UNION`s and duplicate schema changes. |

* **Recommendation:** **Class Table Inheritance**, because `PhysicalProduct` (weight, dimensions) and `DigitalProduct` (download URL, license key) have distinct mandatory attributes requiring `NOT NULL` integrity, while catalog listings can query the base `product` table directly.

---

### Question 5(c) [2 Marks]
**Question:** The checkout form marks invalid fields only by turning the border red, with no message. Identify the UI design principle violated and propose two improvements.

**Answer:**
* **Principle Violated:** **Accessibility (Do Not Rely on Color Alone)** and **Constructive Error Feedback** (users cannot see *why* the field failed validation, and color-blind users may miss the red border).
* **Two Improvements:**
  1. **Inline Descriptive Error Messages:** Display clear text directly beneath each invalid field explaining the exact rule violated (e.g., *"Card number must be 16 digits"*).
  2. **Non-Color Visual Indicators & ARIA:** Pair the red border with a warning icon (`!`) and attach `aria-invalid="true"` so screen readers announce the error.