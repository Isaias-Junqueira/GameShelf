package com.gameshelf.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class VerificationEmailSender {

    private final JavaMailSender mailSender;
    private final String senderAddress;
    private final String frontendUrl;

    public VerificationEmailSender(
            JavaMailSender mailSender,
            @Value("${gameshelf.mail.from:gameshelf@localhost}") String senderAddress,
            @Value("${gameshelf.frontend-url:http://localhost:4200}") String frontendUrl
    ) {
        this.mailSender = mailSender;
        this.senderAddress = senderAddress;
        this.frontendUrl = frontendUrl.replaceAll("/+$", "");
    }

    public void sendVerification(String email, String username, String token) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(senderAddress);
        message.setTo(email);
        message.setSubject("Confirm your GameShelf account");
        message.setText("""
                Hello %s,

                Confirm your GameShelf account using this link:
                %s/verify-email?token=%s

                This link expires in 24 hours. If you did not create this account,
                you can ignore this message.
                """.formatted(username, frontendUrl, token));
        mailSender.send(message);
    }
}
