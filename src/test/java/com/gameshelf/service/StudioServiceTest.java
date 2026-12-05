package com.gameshelf.service;

import com.gameshelf.dto.StudioRequest;
import com.gameshelf.dto.StudioResponse;
import com.gameshelf.entity.AppUser;
import com.gameshelf.entity.Studio;
import com.gameshelf.exception.StudioNotFoundException;
import com.gameshelf.repository.AppUserRepository;
import com.gameshelf.repository.StudioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StudioServiceTest {

    @Mock
    private StudioRepository repository;

    @Mock
    private AppUserRepository userRepository;

    @InjectMocks
    private StudioService service;

    @Test
    void createsStudio() {
        AppUser owner = new AppUser("demo", "hash");
        Studio studio = new Studio("Team Cherry", "Australia", owner);
        when(userRepository.findByUsername("demo")).thenReturn(Optional.of(owner));
        when(repository.save(any(Studio.class))).thenReturn(studio);

        StudioResponse response = service.create(
                "demo",
                new StudioRequest(" Team Cherry ", " Australia ")
        );

        assertThat(response.name()).isEqualTo("Team Cherry");
        assertThat(response.country()).isEqualTo("Australia");
        verify(repository).save(any(Studio.class));
    }

    @Test
    void listsStudios() {
        when(repository.findAllByOwnerUsernameOrderByNameAsc("demo")).thenReturn(List.of(
                new Studio("Nintendo", "Japan", new AppUser("demo", "hash"))
        ));

        assertThat(service.findAll("demo"))
                .extracting(StudioResponse::name)
                .containsExactly("Nintendo");
    }

    @Test
    void rejectsMissingStudio() {
        when(repository.findByIdAndOwnerUsername(99L, "demo")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById("demo", 99L))
                .isInstanceOf(StudioNotFoundException.class)
                .hasMessage("Studio not found: 99");
    }

    @Test
    void deletesExistingStudio() {
        Studio studio = new Studio("Nintendo", "Japan", new AppUser("demo", "hash"));
        when(repository.findByIdAndOwnerUsername(1L, "demo")).thenReturn(Optional.of(studio));

        service.delete("demo", 1L);

        verify(repository).delete(studio);
    }
}
