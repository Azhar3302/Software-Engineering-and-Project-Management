# Student Management REST API Using Spring Boot

- **Submitted By:** Azharul Islam
- **Student ID:** IT24031
- **Department:** ICT

---

## 1. Introduction
Representational State Transfer (REST) is an architectural style widely used for building scalable web services that communicate over HTTP using lightweight data formats such as JSON. Spring Boot simplifies Java backend development by eliminating boilerplate configuration, embedding an Apache Tomcat server, and providing annotations such as `@RestController`, `@RequestMapping`, and `@RequestBody`.

The objective of this assignment is to design and implement a **Student Management REST API** using Java, Spring Boot, Spring Web, and Maven. The application supports all core CRUD (Create, Read, Update, Delete) operations on student records—storing `id`, `name`, `email`, `department`, and `semester`—in an in-memory `LinkedHashMap`. Beyond the core requirements, the API also implements `ResponseEntity`, appropriate HTTP status codes (`200 OK`, `201 Created`, `400 Bad Request`, `404 Not Found`, `409 Conflict`), and basic input validation. All endpoints were verified using Postman.

---

## 2. Project Structure
The project follows the standard Maven directory layout:

```text
student-api/
├── pom.xml                                                 # Maven dependencies & build configuration
└── src/
    └── main/
        ├── java/com/example/studentapi/
        │   ├── StudentApiApplication.java                  # Main entry point (@SpringBootApplication)
        │   ├── model/
        │   │   └── Student.java                            # Student POJO (id, name, email, department, semester)
        │   └── controller/
        │       └── StudentController.java                  # REST controller handling all CRUD endpoints
        └── resources/
            └── application.properties                      # Server port and application metadata
```

- **`StudentApiApplication.java`**: Bootstraps the Spring Boot application and starts the embedded Tomcat server on port `8080`.
- **`Student.java`**: Represents the data model with private fields, default and parameterized constructors, and standard getters/setters for automatic JSON serialization and deserialization via Jackson.
- **`StudentController.java`**: Annotated with `@RestController` and `@RequestMapping("/api/students")`. Manages in-memory storage using a `LinkedHashMap<Long, Student>`, validates incoming payloads, and returns structured `ResponseEntity` objects.

---

## 3. API Endpoint Descriptions

| HTTP Method | Endpoint | Purpose | Request Body | Status Codes |
| :--- | :--- | :--- | :--- | :--- |
| **POST** | `/api/students` | Adds a new student record | JSON (`id`, `name`, `email`, `department`, `semester`) | `201 Created`, `400 Bad Request`, `409 Conflict` |
| **GET** | `/api/students` | Retrieves all stored students | None | `200 OK` |
| **GET** | `/api/students/{id}` | Retrieves a single student by ID | None | `200 OK`, `404 Not Found` |
| **PUT** | `/api/students/{id}` | Updates an existing student's details | JSON (`name`, `email`, `department`, `semester`) | `200 OK`, `400 Bad Request`, `404 Not Found` |
| **DELETE** | `/api/students/{id}` | Deletes a student record by ID | None | `200 OK`, `404 Not Found` |

### Key Implementation Highlights
- **Validation:** Every `POST` and `PUT` request is checked to ensure required fields (`name`, `department`, `semester`) are non-empty, `id` is positive, and `email` contains `@`. Invalid inputs return `400 Bad Request` with a clear JSON error message.
- **Error Handling:** Requesting, updating, or deleting a non-existent student ID returns `404 Not Found`. Attempting to insert a duplicate ID returns `409 Conflict`.

---

## 4. Postman Testing Screenshots

### 4.1 Add a Student (`POST /api/students`)
- **URL:** `http://localhost:8080/api/students`
- **Request Body:**
```json
{
  "id": 101,
  "name": "Rahim Ahmed",
  "email": "rahim@gmail.com",
  "department": "CSE",
  "semester": "5th"
}
```
- **Expected Result:** `201 Created` returning the saved student JSON.
- **[Insert Postman Screenshot of POST /api/students Here]**

---

### 4.2 View All Students (`GET /api/students`)
- **URL:** `http://localhost:8080/api/students`
- **Expected Result:** `200 OK` returning a JSON array containing all added students.
- **[Insert Postman Screenshot of GET /api/students Here]**

---

### 4.3 View Student by ID (`GET /api/students/101`)
- **URL:** `http://localhost:8080/api/students/101`
- **Expected Result:** `200 OK` returning the JSON object for student `101` (or `404 Not Found` if invalid ID).
- **[Insert Postman Screenshot of GET /api/students/101 Here]**

---

### 4.4 Update Student (`PUT /api/students/101`)
- **URL:** `http://localhost:8080/api/students/101`
- **Request Body:**
```json
{
  "id": 101,
  "name": "Rahim Ahmed",
  "email": "rahim.ahmed@gmail.com",
  "department": "CSE",
  "semester": "6th"
}
```
- **Expected Result:** `200 OK` returning the updated student JSON.
- **[Insert Postman Screenshot of PUT /api/students/101 Here]**

---

### 4.5 Delete Student (`DELETE /api/students/101`)
- **URL:** `http://localhost:8080/api/students/101`
- **Expected Result:** `200 OK` returning `{"message": "Student deleted successfully with ID: 101"}`.
- **[Insert Postman Screenshot of DELETE /api/students/101 Here]**

---

## 5. Conclusion
This assignment successfully demonstrated how to build and test a complete RESTful web service using Spring Boot. By structuring the application into a dedicated model and REST controller, all five CRUD endpoints were implemented cleanly without manual servlet configuration. Incorporating `ResponseEntity`, meaningful HTTP status codes, and input validation further aligned the API with real-world REST best practices. As a future enhancement, the in-memory `LinkedHashMap` can be replaced with Spring Data JPA and a relational database such as MySQL or PostgreSQL for persistent storage.
