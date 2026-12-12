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

    public List<Student> findAll() { return students; }
    public Optional<Student> findById(String id) {
        String normalizedId = id.matches("\\d+") ? "S-" + id : id;
        return students.stream().filter(s -> s.id().equalsIgnoreCase(normalizedId)).findFirst();
    }
}
