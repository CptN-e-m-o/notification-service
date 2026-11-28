package org.example.notificationservice.service;

import org.example.notificationservice.event.UserEvent;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private final JavaMailSender mailSender;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendNotification(UserEvent event) {
        SimpleMailMessage message = new SimpleMailMessage();

        message.setFrom("no-reply@example.com");
        message.setTo(event.email());

        String subject = "";
        String body = "";

        switch (event.operation()) {
            case CREATED -> {
                subject = "Аккаунт создан";
                body = "Здравствуйте! Ваш аккаунт на сайте был успешно создан.";
            }
            case DELETED -> {
                subject = "Аккаунт удалён";
                body = "Здравствуйте! Ваш аккаунт был удалён.";
            }
        }

        message.setSubject(subject);
        message.setText(body);

        mailSender.send(message);
    }
}
