package com.buddyfinder.notification.infrastructure;

import com.buddyfinder.notification.application.NotificationService;
import com.buddyfinder.notification.domain.ConnectionRequest;
import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

public class ConnectionConsumerTest {
    @Test
    public void testReceivedRequestIsForwardedToNotificationService() {
        NotificationService notificationService = mock(NotificationService.class);
        ConnectionConsumer consumer = new ConnectionConsumer(notificationService);
        ConnectionRequest request = new ConnectionRequest(
                "request-1", "S-1", "Alex", "Computer Science");

        consumer.receive(request);

        verify(notificationService).processConnectionRequest(request);
    }
}
