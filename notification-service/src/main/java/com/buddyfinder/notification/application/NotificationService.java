package com.buddyfinder.notification.application;

import com.buddyfinder.notification.domain.ConnectionObserver;
import com.buddyfinder.notification.domain.ConnectionRequest;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@Service
public class NotificationService {
    private final List<ConnectionObserver> observers = new CopyOnWriteArrayList<>();

    public void addObserver(ConnectionObserver observer) {
        observers.add(observer);
    }

    public void processConnectionRequest(ConnectionRequest request) {
        notifyObservers(request);
    }

    private void notifyObservers(ConnectionRequest request) {
        for (ConnectionObserver observer : observers) {
            observer.update(request);
        }
    }
}
