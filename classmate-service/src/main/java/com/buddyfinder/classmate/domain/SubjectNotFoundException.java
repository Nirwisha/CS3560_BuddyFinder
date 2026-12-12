package com.buddyfinder.classmate.domain;

public class SubjectNotFoundException extends RuntimeException {
    public SubjectNotFoundException(String subject) {
        super("Subject not found: " + subject);
    }
}
