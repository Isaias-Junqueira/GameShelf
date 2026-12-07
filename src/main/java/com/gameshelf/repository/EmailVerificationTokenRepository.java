package com.gameshelf.repository;

import com.gameshelf.entity.EmailVerificationToken;
import com.gameshelf.entity.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.Optional;

public interface EmailVerificationTokenRepository
        extends JpaRepository<EmailVerificationToken, Long> {

    Optional<EmailVerificationToken> findByUser(AppUser user);

    Optional<EmailVerificationToken> findByTokenHashAndExpiresAtAfter(
            String tokenHash,
            Instant now
    );
}
