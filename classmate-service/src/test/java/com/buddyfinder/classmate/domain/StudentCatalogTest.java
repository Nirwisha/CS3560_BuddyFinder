package com.buddyfinder.classmate.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class StudentCatalogTest {
    @Test
    public void testFindByExistingStudentIdReturnsStudent() {
        StudentCatalog catalog = new StudentCatalog();

        Student expected = new Student("S-1", "Alex", "Computer Science");
        Student actual = catalog.findById("S-1").orElseThrow();

        assertEquals(expected, actual);
    }

    @Test
    public void testFindByNumericStudentIdReturnsStudent() {
        StudentCatalog catalog = new StudentCatalog();

        Student expected = new Student("S-1", "Alex", "Computer Science");
        Student actual = catalog.findById("1").orElseThrow();

        assertEquals(expected, actual);
    }

    @Test
    public void testFindByUnknownStudentIdReturnsEmpty() {
        StudentCatalog catalog = new StudentCatalog();

        boolean expected = false;
        boolean actual = catalog.findById("99").isPresent();

        assertEquals(expected, actual);
    }

    @Test
    public void testExistingSubjectIsCaseInsensitive() {
        StudentCatalog catalog = new StudentCatalog();

        boolean expected = true;
        boolean actual = catalog.subjectExists("mathematics");

        assertEquals(expected, actual);
    }

    @Test
    public void testUnknownSubjectDoesNotExist() {
        StudentCatalog catalog = new StudentCatalog();

        boolean expected = false;
        boolean actual = catalog.subjectExists("Chemistry");

        assertEquals(expected, actual);
    }
}
