package com.buddyfinder.notification.application;

import com.buddyfinder.notification.domain.ConnectionObserver;
import com.buddyfinder.notification.domain.ConnectionRequest;
import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

public class NotificationServiceTest {
    @Test
    public void testObserverRegistrationAndProcessing() {
        NotificationService notificationService = new NotificationService();
        ConnectionObserver observer = mock(ConnectionObserver.class);
        ConnectionRequest request = new ConnectionRequest(
                "request-1", "S-1", "Alex", "Computer Science");

        notificationService.addObserver(observer);
        notificationService.processConnectionRequest(request);

        verify(observer).update(request);
    }
}
