
package org.example.notificationservice.service;

import com.icegreen.greenmail.junit5.GreenMailExtension;
import com.icegreen.greenmail.util.ServerSetupTest;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import org.example.notificationservice.event.UserEvent;
import org.example.notificationservice.event.UserOperation;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.NONE,
        properties = {
                "spring.mail.host=127.0.0.1",
                "spring.mail.port=3025",
                "spring.kafka.listener.auto-startup=false"
        }
)
class EmailServiceTest {

    @RegisterExtension
    static GreenMailExtension greenMail =
            new GreenMailExtension(ServerSetupTest.SMTP);

    @Autowired
    private EmailService emailService;

    @Test
    void sendNotification_whenCreated_sendsEmail() throws Exception {
        UserEvent event = new UserEvent(
                UserOperation.CREATED,
                "test11@test.com"
        );

        emailService.sendNotification(event);

        MimeMessage[] messages = greenMail.getReceivedMessages();

        assertEquals(1, messages.length);

        MimeMessage message = messages[0];

        assertEquals("Аккаунт создан", message.getSubject());

        assertEquals(1, message.getAllRecipients().length);

        InternetAddress recipient =
                (InternetAddress) message.getAllRecipients()[0];

        assertEquals("test11@test.com", recipient.getAddress());

        assertEquals(
                "Здравствуйте! Ваш аккаунт на сайте был успешно создан.",
                message.getContent()
        );
    }

    @Test
    void sendNotification_whenDeleted_sendsEmail() throws Exception {
        UserEvent event = new UserEvent(
                UserOperation.DELETED,
                "test11@test.com"
        );

        emailService.sendNotification(event);

        MimeMessage[] messages = greenMail.getReceivedMessages();

        assertEquals(1, messages.length);

        MimeMessage message = messages[0];

        assertEquals("Аккаунт удалён", message.getSubject());

        assertEquals(1, message.getAllRecipients().length);

        InternetAddress recipient =
                (InternetAddress) message.getAllRecipients()[0];

        assertEquals("test11@test.com", recipient.getAddress());

        assertEquals(
                "Здравствуйте! Ваш аккаунт был удалён.",
                message.getContent()
        );
    }
}
