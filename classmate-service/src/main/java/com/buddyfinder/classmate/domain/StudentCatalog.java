package com.buddyfinder.classmate.domain;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Component;

@Component
public class StudentCatalog {
    private final List<Student> students = List.of(
            new Student("S-1", "Alex", "Computer Science"),
            new Student("S-2", "Jordan", "Computer Science"),
            new Student("S-3", "Sam", "Mathematics"),
            new Student("S-4", "Taylor", "Biology"),
            new Student("S-5", "Casey", "Mathematics"));

    public List<Student> findAll() {
        return students;
    }

    public boolean subjectExists(String subject) {
        return students.stream()
                .anyMatch(student -> student.subject().equalsIgnoreCase(subject.trim()));
    }

    public Optional<Student> findById(String id) {
        String normalizedStudentId = normalizeStudentId(id);
        return students.stream()
                .filter(student -> student.id().equalsIgnoreCase(normalizedStudentId))
                .findFirst();
    }

    private String normalizeStudentId(String id) {
        if (id.matches("\\d+")) {
            return "S-" + id;
        }
        return id;
    }
}
