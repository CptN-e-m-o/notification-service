
package org.example.notificationservice.controller;

import org.example.notificationservice.event.UserEvent;
import org.example.notificationservice.event.UserOperation;
import org.example.notificationservice.service.EmailService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(NotificationController.class)
class NotificationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private EmailService emailService;


    @Test
    void sendNotification_withValidData_returns204() throws Exception {
        mockMvc.perform(post("/api/notifications/send")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "operation": "CREATED",
                                "email": "test@test.com"
                            }
                            """))
                .andExpect(status().isNoContent());

        verify(emailService).sendNotification(
                new UserEvent(UserOperation.CREATED, "test@test.com")
        );
    }

    @Test
    void sendNotification_withInvalidEmail_returns400() throws Exception {
        mockMvc.perform(post("/api/notifications/send")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "operation": "CREATED",
                                "email": "invalid-email"
                            }
                            """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(emailService);
    }


    @Test
    void sendNotification_withoutOperation_returns400() throws Exception {
        mockMvc.perform(post("/api/notifications/send")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "email": "test@test.com"
                            }
                            """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(emailService);
    }
}
