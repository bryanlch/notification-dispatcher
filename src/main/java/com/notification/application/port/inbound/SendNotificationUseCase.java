package com.notification.application.port.inbound;

import com.notification.domain.model.Notification;

public interface SendNotificationUseCase {
    void send(Notification notification);
}
