package com.buddyfinder.notification.infrastructure;

import com.buddyfinder.notification.application.NotificationService;
import com.buddyfinder.notification.domain.ConnectionRequest;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class ConnectionConsumer {
    private final NotificationService notificationService;

    public ConnectionConsumer(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @RabbitListener(queues = "${app.rabbit.queue}")
    public void receive(ConnectionRequest request) {
        notificationService.processConnectionRequest(request);
    }
}
