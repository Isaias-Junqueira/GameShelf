package com.gameshelf.service;

import com.gameshelf.dto.RegisterRequest;
import com.gameshelf.entity.AppUser;
import com.gameshelf.exception.UsernameAlreadyExistsException;
import com.gameshelf.repository.AppUserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RegistrationServiceTest {

    @Mock
    private AppUserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private RegistrationService service;

    @Test
    void registersNormalizedUsernameWithEncodedPassword() {
        when(userRepository.existsByUsername("player_one")).thenReturn(false);
        when(passwordEncoder.encode("a-long-password")).thenReturn("encoded-password");

        service.register(new RegisterRequest("Player_One", "a-long-password"));

        ArgumentCaptor<AppUser> userCaptor = ArgumentCaptor.forClass(AppUser.class);
        verify(userRepository).saveAndFlush(userCaptor.capture());
        assertThat(userCaptor.getValue().getUsername()).isEqualTo("player_one");
        assertThat(userCaptor.getValue().getPasswordHash()).isEqualTo("encoded-password");
    }

    @Test
    void rejectsExistingUsername() {
        when(userRepository.existsByUsername("player_one")).thenReturn(true);

        assertThatThrownBy(() ->
                service.register(new RegisterRequest("Player_One", "a-long-password")))
                .isInstanceOf(UsernameAlreadyExistsException.class);

        verifyNoInteractions(passwordEncoder);
    }
}
