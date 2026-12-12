package com.buddyfinder.classmate.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class MatchingStrategyFactoryTest {
    @Test
    public void testSubjectTypeCreatesSubjectStrategy() {
        MatchingStrategyFactory factory = new MatchingStrategyFactory();

        MatchingStrategy expected = new SubjectMatchingStrategy();
        MatchingStrategy actual = factory.createStrategy("subject");

        assertEquals(expected.getClass(), actual.getClass());
    }

    @Test
    public void testNameTypeCreatesNameStrategy() {
        MatchingStrategyFactory factory = new MatchingStrategyFactory();

        MatchingStrategy expected = new NameMatchingStrategy();
        MatchingStrategy actual = factory.createStrategy("name");

        assertEquals(expected.getClass(), actual.getClass());
    }

    @Test
    public void testInvalidTypeThrowsInvalidMatchTypeException() {
        MatchingStrategyFactory factory = new MatchingStrategyFactory();

        InvalidMatchTypeException exception = assertThrows(
                InvalidMatchTypeException.class,
                () -> factory.createStrategy("major"));
        String expectedMessage = "Unsupported matching type: major";
        String actualMessage = exception.getMessage();

        assertEquals(expectedMessage, actualMessage);
    }
}
