package com.buddyfinder.classmate.domain;

public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String subject) {
        super("No resource found for subject: " + subject); 
    }
}
