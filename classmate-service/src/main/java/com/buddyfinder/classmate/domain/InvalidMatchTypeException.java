package com.buddyfinder.classmate.domain;

public class InvalidMatchTypeException extends RuntimeException {
    public InvalidMatchTypeException(String type) {
        super("Unsupported matching type: " + type);
    }
}
