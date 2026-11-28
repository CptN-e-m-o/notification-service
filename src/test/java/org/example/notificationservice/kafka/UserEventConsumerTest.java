
package org.example.notificationservice.kafka;

import com.icegreen.greenmail.junit5.GreenMailExtension;
import com.icegreen.greenmail.util.ServerSetupTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.kafka.KafkaContainer;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import java.util.concurrent.TimeUnit;

import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.NONE,
        properties = {
                "spring.mail.host=127.0.0.1",
                "spring.mail.port=3025",
                "spring.kafka.consumer.group-id=notification-service-integration-test",
                "spring.kafka.consumer.auto-offset-reset=earliest",
                "spring.kafka.producer.key-serializer=org.apache.kafka.common.serialization.StringSerializer",
                "spring.kafka.producer.value-serializer=org.apache.kafka.common.serialization.StringSerializer"
        }
)
@Testcontainers
class UserEventConsumerTest {

    @Container
    static KafkaContainer kafka =
            new KafkaContainer("apache/kafka:4.1.2");

    @RegisterExtension
    static GreenMailExtension greenMail =
            new GreenMailExtension(ServerSetupTest.SMTP);

    @DynamicPropertySource
    static void configureKafka(DynamicPropertyRegistry registry) {
        registry.add(
                "spring.kafka.bootstrap-servers",
                kafka::getBootstrapServers
        );
    }

    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;


    @Test
    void whenCreatedEventReceived_sendsEmail() throws Exception {
        String json = """
            {
                "operation": "CREATED",
                "email": "test@test.com"
            }
            """;

        kafkaTemplate.send("user-events", "test@test.com", json)
                .get(10, TimeUnit.SECONDS);

        assertTrue(greenMail.waitForIncomingEmail(10000, 1));

        MimeMessage[] messages = greenMail.getReceivedMessages();

        assertEquals(1, messages.length);

        MimeMessage message = messages[0];

        assertEquals("Аккаунт создан", message.getSubject());

        assertEquals(1, message.getAllRecipients().length);

        InternetAddress recipient =
                (InternetAddress) message.getAllRecipients()[0];

        assertEquals("test@test.com", recipient.getAddress());

        assertEquals(
                "Здравствуйте! Ваш аккаунт на сайте был успешно создан.",
                message.getContent()
        );
    }

    @Test
    void whenDeletedEventReceived_sendsEmail() throws Exception {
        String json = """
            {
                "operation": "DELETED",
                "email": "deleted@test.com"
            }
            """;

        kafkaTemplate.send("user-events", "test@test.com", json)
                .get(10, TimeUnit.SECONDS);

        assertTrue(greenMail.waitForIncomingEmail(10000, 1));

        MimeMessage[] messages = greenMail.getReceivedMessages();

        assertEquals(1, messages.length);

        MimeMessage message = messages[0];

        assertEquals("Аккаунт удалён", message.getSubject());

        assertEquals(1, message.getAllRecipients().length);

        InternetAddress recipient =
                (InternetAddress) message.getAllRecipients()[0];

        assertEquals("deleted@test.com", recipient.getAddress());

        assertEquals(
                "Здравствуйте! Ваш аккаунт был удалён.",
                message.getContent()
        );
    }

}
