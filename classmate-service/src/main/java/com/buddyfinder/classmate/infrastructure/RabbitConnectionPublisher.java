package com.buddyfinder.classmate.infrastructure;

import com.buddyfinder.classmate.domain.BrokerUnavailableException;
import com.buddyfinder.classmate.domain.ConnectionPublisher;
import com.buddyfinder.classmate.domain.ConnectionRequest;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class RabbitConnectionPublisher implements ConnectionPublisher {
    private final RabbitTemplate rabbitTemplate;
    private final String queue;
    private final long confirmationTimeoutMs;

    public RabbitConnectionPublisher(RabbitTemplate rabbitTemplate,
                                     @Value("${app.rabbit.queue}") String queue,
                                     @Value("${app.rabbit.confirmation-timeout-ms}") long confirmationTimeoutMs) {
        this.rabbitTemplate = rabbitTemplate;
        this.queue = queue;
        this.confirmationTimeoutMs = confirmationTimeoutMs;
    }
    @Override public void publish(ConnectionRequest request) {
        try {
            Boolean confirmed = rabbitTemplate.invoke(operations -> {
                operations.convertAndSend(queue, request);
                return operations.waitForConfirms(confirmationTimeoutMs);
            });
            if (!Boolean.TRUE.equals(confirmed)) throw new BrokerUnavailableException(new IllegalStateException("Publisher confirmation failed"));
        } catch (BrokerUnavailableException exception) { throw exception; }
        catch (RuntimeException exception) { throw new BrokerUnavailableException(exception); }
    }
}
