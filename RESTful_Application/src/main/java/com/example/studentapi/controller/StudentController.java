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
