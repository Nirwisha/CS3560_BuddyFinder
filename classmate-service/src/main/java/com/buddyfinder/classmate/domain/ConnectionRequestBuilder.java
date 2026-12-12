package com.buddyfinder.classmate.domain;

import java.util.UUID;

public class ConnectionRequestBuilder {
    private String requestId;
    private Student student;

    public ConnectionRequestBuilder setRequestId(String requestId) {
        this.requestId = requestId;
        return this;
    }

    public ConnectionRequestBuilder setStudent(Student student) {
        this.student = student;
        return this;
    }

    public ConnectionRequest build() {
        String connectionRequestId = requestId;
        if (connectionRequestId == null) {
            connectionRequestId = generateRequestId();
        }
        return new ConnectionRequest(
                connectionRequestId,
                student.id(),
                student.name(),
                student.subject());
    }

    private String generateRequestId() {
        return UUID.randomUUID().toString();
    }
}
