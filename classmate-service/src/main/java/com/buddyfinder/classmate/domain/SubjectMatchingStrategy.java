package com.buddyfinder.classmate.domain;

public class SubjectMatchingStrategy implements MatchingStrategy {
    @Override
    public boolean matches(Student student, String query) {
        return student.subject().equalsIgnoreCase(query.trim());
    }
}
