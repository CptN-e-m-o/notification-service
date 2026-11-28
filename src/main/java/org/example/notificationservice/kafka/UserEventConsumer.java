
package org.example.notificationservice.kafka;

import org.example.notificationservice.event.UserEvent;
import org.example.notificationservice.service.EmailService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class UserEventConsumer {

    private final EmailService emailService;

    public UserEventConsumer(EmailService emailService) {
        this.emailService = emailService;
    }

    @KafkaListener(topics = "${app.kafka.user-events-topic}")
    public void listen(UserEvent event) {
        System.out.println("Операция: " + event.operation());
        System.out.println("Email: " + event.email());

        emailService.sendNotification(event);

        System.out.println("Письмо отправлено в SMTP");
    }
}
