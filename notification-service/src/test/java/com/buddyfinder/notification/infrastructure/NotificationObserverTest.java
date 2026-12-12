package com.buddyfinder.notification.infrastructure;

import com.buddyfinder.notification.application.NotificationService;
import com.buddyfinder.notification.domain.ConnectionRequest;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

public class NotificationObserverTest {
    @Test
    public void testConstructorRegistersObserver() {
        NotificationService notificationService = mock(NotificationService.class);

        new NotificationObserver(notificationService);

        verify(notificationService).addObserver(org.mockito.ArgumentMatchers.any(NotificationObserver.class));
    }

    @Test
    public void testUpdateDisplaysNotification() {
        NotificationService notificationService = mock(NotificationService.class);
        NotificationObserver observer = new NotificationObserver(notificationService);
        ConnectionRequest request = new ConnectionRequest(
                "request-1", "S-1", "Alex", "Computer Science");
        PrintStream originalOutput = System.out;
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        System.setOut(new PrintStream(output));

        try {
            observer.update(request);
        } finally {
            System.setOut(originalOutput);
        }

        String expected = "[NOTIFICATION] Connection request for Alex (S-1, Computer Science) [requestId=request-1]" + System.lineSeparator();
        String actual = output.toString();
        assertEquals(expected, actual);
    }
}
