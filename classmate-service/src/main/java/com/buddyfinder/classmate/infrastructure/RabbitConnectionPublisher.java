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
    private final String queueName;
    private final long confirmationTimeoutMs;

    public RabbitConnectionPublisher(
            RabbitTemplate rabbitTemplate,
            @Value("${app.rabbit.queue}") String queueName,
            @Value("${app.rabbit.confirmation-timeout-ms}") long confirmationTimeoutMs) {
        this.rabbitTemplate = rabbitTemplate;
        this.queueName = queueName;
        this.confirmationTimeoutMs = confirmationTimeoutMs;
    }

    @Override
    public void publish(ConnectionRequest request) {
        try {
            boolean publicationConfirmed = publishAndWaitForConfirmation(request);
            if (!publicationConfirmed) {
                throw new BrokerUnavailableException(new IllegalStateException("Publisher confirmation failed"));
            }
        } catch (BrokerUnavailableException exception) {
            throw exception;
        } catch (RuntimeException exception) {
            throw new BrokerUnavailableException(exception);
        }
    }

    private boolean publishAndWaitForConfirmation(ConnectionRequest request) {
        return Boolean.TRUE.equals(rabbitTemplate.invoke(operations -> {
            operations.convertAndSend(queueName, request);
            return operations.waitForConfirms(confirmationTimeoutMs);
        }));
    }
}
