# Student Management REST API (Spring Boot)

**Author:** Azharul Islam\
**Student ID:** IT24031\
**Department:** ICT

A RESTful web application built with **Java** and **Spring Boot** that performs full CRUD (Create, Read, Update, Delete) operations for managing student records using in-memory storage (`LinkedHashMap`), `ResponseEntity`, custom HTTP status codes (`200`, `201`, `400`, `404`, `409`), and input validation.

---

## 1. What to Download

Before starting, download and install the following tools:

1. **Java Development Kit (JDK 17 or 21)**
   * Download from [Adoptium (Eclipse Temurin)](https://adoptium.net/) or [Oracle JDK](https://www.oracle.com/java/technologies/downloads/).
   * Verify installation by running `java -version` in your terminal/command prompt.
2. **IntelliJ IDEA**
   * Download **IntelliJ IDEA Community Edition** (free) from [JetBrains](https://www.jetbrains.com/idea/download/).
3. **Spring Boot Project Template (Spring Initializr)**
   * Go to <https://start.spring.io> and configure:
     * **Project:** Maven
     * **Language:** Java
     * **Spring Boot:** Latest stable (non-SNAPSHOT)
     * **Group:** `com.example`
     * **Artifact:** `student-api`
     * **Packaging:** Jar
     * **Java:** `17` (or match your installed JDK)
     * **Dependencies:** Click **Add Dependencies** → select **Spring Web**
   * Click **Generate** to download the `.zip` file, then unzip it.
4. **Postman**
   * Download the desktop app from <https://www.postman.com/downloads/> to test your API endpoints and capture screenshots for your report.

---

## 2. Tech Stack

* **Java:** 17 (or 21)
* **Framework:** Spring Boot 3.x (Spring Web)
* **Build Tool:** Maven
* **Storage:** In-memory `LinkedHashMap` (no database setup required)
* **API Testing:** Postman

---

## 3. Project Structure

```text
student-api/
├── pom.xml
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

## 4. Complete Source Code

### `pom.xml`

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>3.4.1</version>
        <relativePath/>
    </parent>

    <groupId>com.example</groupId>
    <artifactId>student-api</artifactId>
    <version>0.0.1-SNAPSHOT</version>
    <name>student-api</name>
    <description>Student Management REST API Using Spring Boot</description>

    <properties>
        <java.version>17</java.version>
    </properties>

    <dependencies>
        <!-- Spring Web for RESTful APIs -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
        </dependency>

        <!-- Testing -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-test</artifactId>
            <scope>test</scope>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
            </plugin>
        </plugins>
    </build>
</project>
```

---

### `src/main/resources/application.properties`

```properties
spring.application.name=student-api
server.port=8080
```

---

### `src/main/java/com/example/studentapi/StudentApiApplication.java`

```java
package com.example.studentapi;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class StudentApiApplication {
    public static void main(String[] args) {
        SpringApplication.run(StudentApiApplication.class, args);
    }
}
```

---

### `src/main/java/com/example/studentapi/model/Student.java`

```java
package com.example.studentapi.model;

public class Student {
    private Long id;
    private String name;
    private String email;
    private String department;
    private String semester;

    public Student() {
    }

    public Student(Long id, String name, String email, String department, String semester) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.department = department;
        this.semester = semester;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public String getSemester() {
        return semester;
    }

    public void setSemester(String semester) {
        this.semester = semester;
    }
}
```

---

### `src/main/java/com/example/studentapi/controller/StudentController.java`

```java
package com.example.studentapi.controller;

import com.example.studentapi.model.Student;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/students")
public class StudentController {

    // In-memory storage preserving insertion order
    private final Map<Long, Student> studentStore = new LinkedHashMap<>();

    // 1. Add a Student (POST /api/students)
    @PostMapping
    public ResponseEntity<?> addStudent(@RequestBody Student student) {
        String validationError = validateStudent(student, true);
        if (validationError != null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", validationError));
        }

        if (studentStore.containsKey(student.getId())) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("error", "Student with ID " + student.getId() + " already exists."));
        }

        studentStore.put(student.getId(), student);
        return ResponseEntity.status(HttpStatus.CREATED).body(student);
    }

    // 2. View All Students (GET /api/students)
    @GetMapping
    public ResponseEntity<List<Student>> getAllStudents() {
        List<Student> students = new ArrayList<>(studentStore.values());
        return ResponseEntity.ok(students);
    }

    // 3. View Student by ID (GET /api/students/{id})
    @GetMapping("/{id}")
    public ResponseEntity<?> getStudentById(@PathVariable Long id) {
        Student student = studentStore.get(id);
        if (student == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Student not found with ID: " + id));
        }
        return ResponseEntity.ok(student);
    }

    // 4. Update Student (PUT /api/students/{id})
    @PutMapping("/{id}")
    public ResponseEntity<?> updateStudent(@PathVariable Long id, @RequestBody Student updatedStudent) {
        if (!studentStore.containsKey(id)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Student not found with ID: " + id));
        }

        String validationError = validateStudent(updatedStudent, false);
        if (validationError != null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", validationError));
        }

        updatedStudent.setId(id); // Keep path ID consistent
        studentStore.put(id, updatedStudent);
        return ResponseEntity.ok(updatedStudent);
    }

    // 5. Delete Student (DELETE /api/students/{id})
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteStudent(@PathVariable Long id) {
        Student removed = studentStore.remove(id);
        if (removed == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Student not found with ID: " + id));
        }
        return ResponseEntity.ok(Map.of("message", "Student deleted successfully with ID: " + id));
    }

    // Helper method for basic validation
    private String validateStudent(Student student, boolean requireId) {
        if (requireId && (student.getId() == null || student.getId() <= 0)) {
            return "A valid positive Student ID is required.";
        }
        if (student.getName() == null || student.getName().trim().isEmpty()) {
            return "Student name is required.";
        }
        if (student.getEmail() == null || !student.getEmail().contains("@")) {
            return "A valid email address is required.";
        }
        if (student.getDepartment() == null || student.getDepartment().trim().isEmpty()) {
            return "Department is required.";
        }
        if (student.getSemester() == null || student.getSemester().trim().isEmpty()) {
            return "Semester is required.";
        }
        return null;
    }
}
```

---

## 5. How to Run the Project

1. Open **IntelliJ IDEA** → click **Open** → select the unzipped `student-api` folder.
2. Wait for Maven to finish downloading dependencies (check the progress bar at the bottom right).
3. Create the `model/Student.java` and `controller/StudentController.java` files using the code above.
4. Open `StudentApiApplication.java` and click the green **Run** icon (or run `mvn spring-boot:run` in the terminal).
5. The server will start at `http://localhost:8080`.

---

## 6. API Endpoints & Postman Testing

| HTTP Method | Endpoint | Description | Success Status |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/students` | Add a new student | `201 Created` |
| `GET` | `/api/students` | Retrieve all students | `200 OK` |
| `GET` | `/api/students/{id}` | Retrieve a student by ID | `200 OK` |
| `PUT` | `/api/students/{id}` | Update an existing student | `200 OK` |
| `DELETE` | `/api/students/{id}` | Delete a student by ID | `200 OK` |

### Sample Postman Requests

**1. Add Student — `POST http://localhost:8080/api/students`**

* Header: `Content-Type: application/json`
* Body → `raw` → `JSON`:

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

* Header: `Content-Type: application/json`
* Body → `raw` → `JSON`:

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