# Student Management REST API (Spring Boot)

- **Name:** Azharul Islam
- **Student ID:** IT24031
- **Department:** ICT

A RESTful web application built with **Java** and **Spring Boot** that performs full CRUD (Create, Read, Update, Delete) operations for managing student records using in-memory storage (`LinkedHashMap`), `ResponseEntity`, custom HTTP status codes (`200`, `201`, `400`, `404`, `409`), and input validation.

---

## Tech Stack
- **Java:** 17 (or 21)
- **Framework:** Spring Boot 3.4.1 (Spring Web)
- **Build Tool:** Maven
- **Storage:** In-memory `LinkedHashMap` (no database setup required)
- **API Testing:** Postman

---

## Prerequisites & Downloads
1. **JDK 17 or 21** (Eclipse Temurin / Oracle JDK)
2. **IntelliJ IDEA** (Community Edition or Ultimate)
3. **Postman** (for testing the 5 endpoints and taking screenshots)

---

## Project Structure

```text
student-api/
├── pom.xml
├── README.md
├── Assignment_Report.md
├── test.http
└── src/
    └── main/
        ├── java/
        │   └── com/
        │       └── example/
        │           └── studentapi/
        │               ├── StudentApiApplication.java
        │               ├── model/
        │               │   └── Student.java
        │               └── controller/
        │                   └── StudentController.java
        └── resources/
            └── application.properties
```

---

## How to Run the Project

1. Unzip `student-api.zip`.
2. Open **IntelliJ IDEA** → **Open** → select the `student-api` folder.
3. Wait for Maven to download dependencies automatically.
4. Open `StudentApiApplication.java` and click the green **Run** icon (or run `mvn spring-boot:run` in the terminal).
5. The server starts on `http://localhost:8080`.

---

## API Endpoints & Postman Testing

| HTTP Method | Endpoint | Description | Success Status |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/students` | Add a new student | `201 Created` |
| `GET` | `/api/students` | Retrieve all students | `200 OK` |
| `GET` | `/api/students/{id}` | Retrieve a student by ID | `200 OK` |
| `PUT` | `/api/students/{id}` | Update an existing student | `200 OK` |
| `DELETE` | `/api/students/{id}` | Delete a student by ID | `200 OK` |

### Sample Postman Requests

**1. Add Student — `POST http://localhost:8080/api/students`**
- Header: `Content-Type: application/json`
- Body (raw JSON):
```json
{
  "id": 101,
  "name": "Rahim Ahmed",
  "email": "rahim@gmail.com",
  "department": "CSE",
  "semester": "5th"
}
```

**2. Get All Students — `GET http://localhost:8080/api/students`**

**3. Get Student by ID — `GET http://localhost:8080/api/students/101`**

**4. Update Student — `PUT http://localhost:8080/api/students/101`**
- Header: `Content-Type: application/json`
- Body (raw JSON):
```json
{
  "id": 101,
  "name": "Rahim Ahmed",
  "email": "rahim.ahmed@gmail.com",
  "department": "CSE",
  "semester": "6th"
}
```

**5. Delete Student — `DELETE http://localhost:8080/api/students/101`**
