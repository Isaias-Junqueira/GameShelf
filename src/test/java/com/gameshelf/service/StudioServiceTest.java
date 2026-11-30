package com.gameshelf.service;

import com.gameshelf.dto.StudioRequest;
import com.gameshelf.dto.StudioResponse;
import com.gameshelf.entity.Studio;
import com.gameshelf.exception.StudioNotFoundException;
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

    @InjectMocks
    private StudioService service;

    @Test
    void createsStudio() {
        Studio studio = new Studio("Team Cherry", "Australia");
        when(repository.save(any(Studio.class))).thenReturn(studio);

        StudioResponse response = service.create(
                new StudioRequest(" Team Cherry ", " Australia ")
        );

        assertThat(response.name()).isEqualTo("Team Cherry");
        assertThat(response.country()).isEqualTo("Australia");
        verify(repository).save(any(Studio.class));
    }

    @Test
    void listsStudios() {
        when(repository.findAll()).thenReturn(List.of(
                new Studio("Nintendo", "Japan")
        ));

        assertThat(service.findAll())
                .extracting(StudioResponse::name)
                .containsExactly("Nintendo");
    }

    @Test
    void rejectsMissingStudio() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(99L))
                .isInstanceOf(StudioNotFoundException.class)
                .hasMessage("Studio not found: 99");
    }

    @Test
    void deletesExistingStudio() {
        Studio studio = new Studio("Nintendo", "Japan");
        when(repository.findById(1L)).thenReturn(Optional.of(studio));

        service.delete(1L);

        verify(repository).delete(studio);
    }
}
