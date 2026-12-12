package com.buddyfinder.classmate.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class SubjectMatchingStrategyTest {
    @Test
    public void testMatchingSubjectReturnsTrue() {
        SubjectMatchingStrategy strategy = new SubjectMatchingStrategy();
        Student student = new Student("S-1", "Alex", "Computer Science");

        boolean expected = true;
        boolean actual = strategy.matches(student, "computer science");

        assertEquals(expected, actual);
    }

    @Test
    public void testDifferentSubjectReturnsFalse() {
        SubjectMatchingStrategy strategy = new SubjectMatchingStrategy();
        Student student = new Student("S-1", "Alex", "Computer Science");

        boolean expected = false;
        boolean actual = strategy.matches(student, "Mathematics");

        assertEquals(expected, actual);
    }
}
