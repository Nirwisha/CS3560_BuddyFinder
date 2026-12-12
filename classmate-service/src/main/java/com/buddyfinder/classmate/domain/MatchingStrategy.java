package com.buddyfinder.classmate.domain;

public interface MatchingStrategy {
    boolean matches(Student student, String query);
}
