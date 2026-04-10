package com.notification.application.port.outbound;

import com.notification.domain.model.Notification;

public interface NotificationSenderPort {
    void send(Notification notification);
    boolean supports(Notification notification);
}
