package com.buddyfinder.classmate.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class NameMatchingStrategyTest {
    @Test
    public void testMatchingNameReturnsTrue() {
        NameMatchingStrategy strategy = new NameMatchingStrategy();
        Student student = new Student("S-1", "Alex", "Computer Science");

        boolean expected = true;
        boolean actual = strategy.matches(student, "alex");

        assertEquals(expected, actual);
    }

    @Test
    public void testDifferentNameReturnsFalse() {
        NameMatchingStrategy strategy = new NameMatchingStrategy();
        Student student = new Student("S-1", "Alex", "Computer Science");

        boolean expected = false;
        boolean actual = strategy.matches(student, "Jordan");

        assertEquals(expected, actual);
    }
}
