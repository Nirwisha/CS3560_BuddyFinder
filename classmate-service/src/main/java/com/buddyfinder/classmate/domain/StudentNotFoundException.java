package com.buddyfinder.classmate.domain;

public class StudentNotFoundException extends RuntimeException {
    public StudentNotFoundException(String id) {
        super("Student not found: " + id);
    }
}
