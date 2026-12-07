package com.gameshelf.service;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class VerificationEmailSenderTest {

    @Test
    void buildsConfirmationLinkFromConfiguredFrontendOrigin() {
        JavaMailSender mailSender = mock(JavaMailSender.class);
        VerificationEmailSender sender = new VerificationEmailSender(
                mailSender,
                "noreply@gameshelf.test",
                "https://gameshelf.example/"
        );

        sender.sendVerification("player@example.com", "player", "raw-token");

        ArgumentCaptor<SimpleMailMessage> messageCaptor =
                ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender).send(messageCaptor.capture());
        SimpleMailMessage message = messageCaptor.getValue();

        assertThat(message.getFrom()).isEqualTo("noreply@gameshelf.test");
        assertThat(message.getTo()).containsExactly("player@example.com");
        assertThat(message.getSubject()).isEqualTo("Confirm your GameShelf account");
        assertThat(message.getText())
                .contains("https://gameshelf.example/verify-email?token=raw-token")
                .contains("expires in 24 hours");
    }
}
