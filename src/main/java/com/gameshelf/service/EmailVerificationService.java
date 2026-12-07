package com.gameshelf.service;

import com.gameshelf.entity.AppUser;
import com.gameshelf.entity.EmailVerificationToken;
import com.gameshelf.exception.InvalidVerificationTokenException;
import com.gameshelf.repository.AppUserRepository;
import com.gameshelf.repository.EmailVerificationTokenRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Locale;
import java.util.Optional;

@Service
public class EmailVerificationService {

    private static final Duration TOKEN_LIFETIME = Duration.ofHours(24);
    private static final Duration RESEND_COOLDOWN = Duration.ofMinutes(1);

    private final AppUserRepository userRepository;
    private final EmailVerificationTokenRepository tokenRepository;
    private final VerificationEmailSender emailSender;
    private final PasswordEncoder passwordEncoder;
    private final Clock clock;
    private final SecureRandom secureRandom = new SecureRandom();

    public EmailVerificationService(
            AppUserRepository userRepository,
            EmailVerificationTokenRepository tokenRepository,
            VerificationEmailSender emailSender,
            PasswordEncoder passwordEncoder,
            Clock clock
    ) {
        this.userRepository = userRepository;
        this.tokenRepository = tokenRepository;
        this.emailSender = emailSender;
        this.passwordEncoder = passwordEncoder;
        this.clock = clock;
    }

    @Transactional
    public void verify(String rawToken) {
        Instant now = clock.instant();
        EmailVerificationToken token = tokenRepository
                .findByTokenHashAndExpiresAtAfter(hashToken(rawToken), now)
                .orElseThrow(InvalidVerificationTokenException::new);

        token.getUser().markEmailVerified();
        tokenRepository.delete(token);
    }

    @Transactional
    public void sendInitialVerification(AppUser user) {
        sendIfAllowed(user);
    }

    @Transactional
    public void resend(String email) {
        userRepository.findByEmail(normalizeEmail(email))
                .filter(user -> !user.isEmailVerified())
                .ifPresent(this::sendIfAllowed);
    }

    @Transactional
    public void beginLegacyEmailVerification(
            String username,
            String password,
            String email
    ) {
        String normalizedUsername = username.trim().toLowerCase(Locale.ROOT);
        String normalizedEmail = normalizeEmail(email);
        Optional<AppUser> possibleUser = userRepository.findByUsername(normalizedUsername);

        if (possibleUser.isEmpty()) {
            return;
        }

        AppUser user = possibleUser.get();
        if (!passwordEncoder.matches(password, user.getPasswordHash())
                || user.isEmailVerified()
                || (user.getEmail() != null && !user.getEmail().equals(normalizedEmail))) {
            return;
        }

        if (user.getEmail() == null) {
            if (userRepository.existsByEmail(normalizedEmail)) {
                return;
            }
            user.setEmail(normalizedEmail);
            userRepository.saveAndFlush(user);
        }

        sendIfAllowed(user);
    }

    private void sendIfAllowed(AppUser user) {
        Instant now = clock.instant();
        Instant lastSentAt = user.getVerificationEmailSentAt();
        if (lastSentAt != null && now.isBefore(lastSentAt.plus(RESEND_COOLDOWN))) {
            return;
        }

        byte[] tokenBytes = new byte[32];
        secureRandom.nextBytes(tokenBytes);
        String rawToken = Base64.getUrlEncoder().withoutPadding().encodeToString(tokenBytes);
        String tokenHash = hashToken(rawToken);
        Instant expiresAt = now.plus(TOKEN_LIFETIME);

        EmailVerificationToken token = tokenRepository.findByUser(user)
                .orElseGet(() -> new EmailVerificationToken(user, tokenHash, expiresAt));
        token.replace(tokenHash, expiresAt);
        tokenRepository.saveAndFlush(token);

        user.recordVerificationEmailSentAt(now);
        userRepository.saveAndFlush(user);
        emailSender.sendVerification(user.getEmail(), user.getUsername(), rawToken);
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private String hashToken(String rawToken) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(rawToken.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (java.security.NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is not available", exception);
        }
    }
}
