package com.buddyfinder.classmate.domain;

import java.util.UUID;

// Builder keeps message construction explicit and easy to extend.
public class ConnectionRequestBuilder {
    private String requestId;
    private Student student;

    public ConnectionRequestBuilder setRequestId(String requestId) { this.requestId = requestId; return this; }
    public ConnectionRequestBuilder setStudent(Student student) { this.student = student; return this; }
    public ConnectionRequest build() {
        return new ConnectionRequest(requestId == null ? UUID.randomUUID().toString() : requestId,
                student.id(), student.name(), student.subject());
    }
}
