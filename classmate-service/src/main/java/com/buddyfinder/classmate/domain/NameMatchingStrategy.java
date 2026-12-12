package com.buddyfinder.classmate.domain;

public class NameMatchingStrategy implements MatchingStrategy {
    @Override
    public boolean matches(Student student, String query) {
        return student.name().equalsIgnoreCase(query.trim());
    }
}
