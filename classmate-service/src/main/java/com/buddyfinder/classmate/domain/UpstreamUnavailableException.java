package com.buddyfinder.classmate.domain;

public class UpstreamUnavailableException extends RuntimeException {
    public UpstreamUnavailableException(Throwable cause) {
        super("Open Library is unavailable", cause);
    }
}
