package com.gameshelf.service;

import com.gameshelf.entity.AppUser;
import com.gameshelf.entity.EmailVerificationToken;
import com.gameshelf.exception.InvalidVerificationTokenException;
import com.gameshelf.repository.AppUserRepository;
import com.gameshelf.repository.EmailVerificationTokenRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.HexFormat;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EmailVerificationServiceTest {

    private static final Instant NOW = Instant.parse("2026-12-07T12:00:00Z");

    @Mock
    private AppUserRepository userRepository;

    @Mock
    private EmailVerificationTokenRepository tokenRepository;

    @Mock
    private VerificationEmailSender emailSender;

    @Mock
    private PasswordEncoder passwordEncoder;

    private EmailVerificationService service;

    @BeforeEach
    void setUp() {
        service = new EmailVerificationService(
                userRepository,
                tokenRepository,
                emailSender,
                passwordEncoder,
                Clock.fixed(NOW, ZoneOffset.UTC)
        );
    }

    @Test
    void sendsHashedExpiringTokenAndConfirmsEmailOnce() throws Exception {
        AppUser user = new AppUser("player", "player@example.com", "password-hash");
        when(tokenRepository.findByUser(user)).thenReturn(Optional.empty());
        when(tokenRepository.saveAndFlush(any(EmailVerificationToken.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        service.sendInitialVerification(user);

        ArgumentCaptor<String> sentToken = ArgumentCaptor.forClass(String.class);
        verify(emailSender).sendVerification(eq("player@example.com"), eq("player"), sentToken.capture());
        ArgumentCaptor<EmailVerificationToken> storedToken =
                ArgumentCaptor.forClass(EmailVerificationToken.class);
        verify(tokenRepository).saveAndFlush(storedToken.capture());

        String rawToken = sentToken.getValue();
        String expectedHash = HexFormat.of().formatHex(
                MessageDigest.getInstance("SHA-256")
                        .digest(rawToken.getBytes(StandardCharsets.UTF_8))
        );
        assertThat(storedToken.getValue().getTokenHash()).isEqualTo(expectedHash);
        assertThat(storedToken.getValue().getTokenHash()).isNotEqualTo(rawToken);
        assertThat(storedToken.getValue().getExpiresAt()).isEqualTo(NOW.plusSeconds(86_400));
        assertThat(user.isEmailVerified()).isFalse();

        when(tokenRepository.findByTokenHashAndExpiresAtAfter(expectedHash, NOW))
                .thenReturn(Optional.of(storedToken.getValue()));
        service.verify(rawToken);

        assertThat(user.isEmailVerified()).isTrue();
        verify(tokenRepository).delete(storedToken.getValue());
    }

    @Test
    void rejectsUnknownOrExpiredToken() {
        when(tokenRepository.findByTokenHashAndExpiresAtAfter(any(), eq(NOW)))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.verify("expired-token"))
                .isInstanceOf(InvalidVerificationTokenException.class);
    }

    @Test
    void enforcesOneMinuteResendCooldown() {
        AppUser user = new AppUser("player", "player@example.com", "password-hash");
        user.recordVerificationEmailSentAt(NOW.minusSeconds(30));
        when(userRepository.findByEmail("player@example.com")).thenReturn(Optional.of(user));

        service.resend(" Player@Example.com ");

        verify(emailSender, never()).sendVerification(any(), any(), any());
        verify(tokenRepository, never()).saveAndFlush(any());
    }

    @Test
    void addsEmailToEligibleLegacyAccountBeforeSendingConfirmation() {
        AppUser legacyUser = new AppUser("legacy_player", "password-hash");
        when(userRepository.findByUsername("legacy_player")).thenReturn(Optional.of(legacyUser));
        when(passwordEncoder.matches("current-password", "password-hash")).thenReturn(true);
        when(userRepository.existsByEmail("legacy@example.com")).thenReturn(false);
        when(tokenRepository.findByUser(legacyUser)).thenReturn(Optional.empty());
        when(tokenRepository.saveAndFlush(any(EmailVerificationToken.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        service.beginLegacyEmailVerification(
                "Legacy_Player",
                "current-password",
                "Legacy@Example.com"
        );

        assertThat(legacyUser.getEmail()).isEqualTo("legacy@example.com");
        assertThat(legacyUser.isEmailVerified()).isFalse();
        verify(emailSender).sendVerification(eq("legacy@example.com"), eq("legacy_player"), any());
    }
}
