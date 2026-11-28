package org.example.notificationservice.controller;

import jakarta.validation.Valid;
import org.example.notificationservice.dto.NotificationRequest;
import org.example.notificationservice.event.UserEvent;
import org.example.notificationservice.service.EmailService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final EmailService emailService;

    public NotificationController(EmailService emailService) {
        this.emailService = emailService;
    }


    @PostMapping("/send")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void sendNotification(@Valid @RequestBody NotificationRequest request) {
        UserEvent event = new UserEvent(
                request.operation(),
                request.email()
        );

        emailService.sendNotification(event);
    }

}
