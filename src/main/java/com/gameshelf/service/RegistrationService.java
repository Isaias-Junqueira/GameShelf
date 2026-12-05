package com.gameshelf.service;

import com.gameshelf.dto.RegisterRequest;
import com.gameshelf.entity.AppUser;
import com.gameshelf.exception.UsernameAlreadyExistsException;
import com.gameshelf.repository.AppUserRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
public class RegistrationService {

    private final AppUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public RegistrationService(
            AppUserRepository userRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public AppUser register(RegisterRequest request) {
        String username = request.username().trim().toLowerCase(Locale.ROOT);
        if (userRepository.existsByUsername(username)) {
            throw new UsernameAlreadyExistsException(username);
        }

        try {
            return userRepository.saveAndFlush(
                    new AppUser(username, passwordEncoder.encode(request.password()))
            );
        } catch (DataIntegrityViolationException exception) {
            throw new UsernameAlreadyExistsException(username);
        }
    }
}
