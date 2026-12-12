package com.buddyfinder.classmate.infrastructure;

import com.buddyfinder.classmate.domain.BrokerUnavailableException;
import com.buddyfinder.classmate.domain.ConnectionRequest;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.rabbit.core.RabbitOperations;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class RabbitConnectionPublisherTest {
    @Test
    public void testSuccessfulConfirmationPublishesRequest() {
        RabbitTemplate rabbitTemplate = mock(RabbitTemplate.class);
        RabbitOperations operations = mock(RabbitOperations.class);
        ConnectionRequest request = new ConnectionRequest(
                "request-1", "S-1", "Alex", "Computer Science");
        when(operations.waitForConfirms(anyLong())).thenReturn(true);
        doAnswer(invocation -> invocation.<RabbitTemplate.OperationsCallback<Boolean>>getArgument(0)
                .doInRabbit(operations))
                .when(rabbitTemplate).invoke(any());
        RabbitConnectionPublisher publisher = new RabbitConnectionPublisher(
                rabbitTemplate, "classmate.connections", 2000);

        publisher.publish(request);

        verify(operations).convertAndSend("classmate.connections", request);
    }

    @Test
    public void testFailedConfirmationThrowsBrokerUnavailableException() {
        RabbitTemplate rabbitTemplate = mock(RabbitTemplate.class);
        RabbitOperations operations = mock(RabbitOperations.class);
        when(operations.waitForConfirms(anyLong())).thenReturn(false);
        doAnswer(invocation -> invocation.<RabbitTemplate.OperationsCallback<Boolean>>getArgument(0)
                .doInRabbit(operations))
                .when(rabbitTemplate).invoke(any());
        RabbitConnectionPublisher publisher = new RabbitConnectionPublisher(
                rabbitTemplate, "classmate.connections", 2000);

        BrokerUnavailableException exception = assertThrows(
                BrokerUnavailableException.class,
                () -> publisher.publish(new ConnectionRequest(
                        "request-1", "S-1", "Alex", "Computer Science")));
        String expectedMessage = "RabbitMQ is unavailable";
        String actualMessage = exception.getMessage();

        assertEquals(expectedMessage, actualMessage);
    }
}
