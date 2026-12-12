package com.buddyfinder.classmate.domain;

public class BrokerUnavailableException extends RuntimeException {
    public BrokerUnavailableException(Throwable cause) {
        super("RabbitMQ is unavailable", cause); 
    }
}
