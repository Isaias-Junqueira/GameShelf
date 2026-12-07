package com.gameshelf.config;

import com.gameshelf.entity.AppUser;
import com.gameshelf.repository.AppUserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

@Component
@ConditionalOnProperty(
        name = "gameshelf.demo.bootstrap-enabled",
        havingValue = "true",
        matchIfMissing = true
)
public class DemoAccountInitializer implements ApplicationRunner {

    private final AppUserRepository userRepository;
    private final JdbcTemplate jdbcTemplate;
    private final PasswordEncoder passwordEncoder;
    private final TransactionTemplate transactionTemplate;
    private final String demoPassword;

    public DemoAccountInitializer(
            AppUserRepository userRepository,
            JdbcTemplate jdbcTemplate,
            PasswordEncoder passwordEncoder,
            TransactionTemplate transactionTemplate,
            @Value("${gameshelf.demo.password}") String demoPassword
    ) {
        this.userRepository = userRepository;
        this.jdbcTemplate = jdbcTemplate;
        this.passwordEncoder = passwordEncoder;
        this.transactionTemplate = transactionTemplate;
        this.demoPassword = demoPassword;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (demoPassword.length() < 12 || demoPassword.length() > 72) {
            throw new IllegalStateException(
                    "GAMESHELF_DEMO_PASSWORD must contain 12 to 72 characters");
        }

        transactionTemplate.executeWithoutResult(status -> {
            AppUser demoUser = userRepository.findByUsername("demo")
                    .orElseGet(() -> new AppUser("demo", ""));
            demoUser.updatePasswordHash(passwordEncoder.encode(demoPassword));
            demoUser.markEmailVerified();
            demoUser = userRepository.save(demoUser);

            jdbcTemplate.update(
                    "UPDATE studios SET owner_id = ? WHERE owner_id IS NULL",
                    demoUser.getId()
            );
            jdbcTemplate.update(
                    "UPDATE games SET owner_id = ? WHERE owner_id IS NULL",
                    demoUser.getId()
            );
        });
    }
}
