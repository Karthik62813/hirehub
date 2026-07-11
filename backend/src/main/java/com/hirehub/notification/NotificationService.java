package com.hirehub.notification;

import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

/**
 * Pushes realtime notifications to a specific user over WebSocket.
 *
 * SimpMessagingTemplate.convertAndSendToUser(email, "/queue/notifications", msg) delivers ONLY
 * to the browser session(s) whose authenticated Principal name equals `email`. The client
 * subscribes to "/user/queue/notifications" and Spring maps it to that private destination.
 *
 * This is the same event-driven idea as Kafka, but for the last hop to the browser: in the
 * microservices version, a Notification service would CONSUME a Kafka "ApplicationStatusChanged"
 * event and then do exactly this WebSocket push.
 */
@Service
@RequiredArgsConstructor
public class NotificationService {

    private final SimpMessagingTemplate messagingTemplate;

    public void notifyUser(String email, NotificationMessage message) {
        messagingTemplate.convertAndSendToUser(email, "/queue/notifications", message);
    }
}
