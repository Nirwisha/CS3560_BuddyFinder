package com.buddyfinder.notification.infrastructure;

import com.buddyfinder.notification.application.NotificationService;
import com.buddyfinder.notification.domain.ConnectionObserver;
import com.buddyfinder.notification.domain.ConnectionRequest;
import org.springframework.stereotype.Component;

@Component
public class NotificationObserver implements ConnectionObserver {
    public NotificationObserver(NotificationService notificationService) {
        notificationService.addObserver(this);
    }

    @Override
    public void update(ConnectionRequest request) {
        System.out.printf("[NOTIFICATION] Connection request for %s (%s, %s) [requestId=%s]%n",
                request.studentName(), request.studentId(), request.subject(), request.requestId());
    }
}
