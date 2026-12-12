package com.buddyfinder.classmate.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class ConnectionRequestBuilderTest {
    @Test
    public void testBuildCreatesConnectionRequest() {
        Student student = new Student("S-1", "Alex", "Computer Science");
        ConnectionRequestBuilder builder = new ConnectionRequestBuilder()
                .setRequestId("request-1")
                .setStudent(student);

        ConnectionRequest expected = new ConnectionRequest(
                "request-1", "S-1", "Alex", "Computer Science");
        ConnectionRequest actual = builder.build();

        assertEquals(expected, actual);
    }

    @Test
    public void testBuildGeneratesRequestIdWhenMissing() {
        Student student = new Student("S-1", "Alex", "Computer Science");

        ConnectionRequest actual = new ConnectionRequestBuilder()
                .setStudent(student)
                .build();

        boolean expected = true;
        boolean actualHasRequestId = actual.requestId() != null && !actual.requestId().isBlank();
        assertEquals(expected, actualHasRequestId);
    }
}
