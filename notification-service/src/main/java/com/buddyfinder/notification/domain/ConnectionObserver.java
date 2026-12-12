package com.buddyfinder.notification.domain;

public interface ConnectionObserver {
    void update(ConnectionRequest request);
}
