package com.gameshelf.service;

import com.gameshelf.dto.GameRequest;
import com.gameshelf.dto.GameResponse;
import com.gameshelf.entity.Game;
import com.gameshelf.entity.Studio;
import com.gameshelf.exception.StudioNotFoundException;
import com.gameshelf.repository.GameRepository;
import com.gameshelf.repository.StudioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GameServiceTest {

    @Mock
    private GameRepository gameRepository;

    @Mock
    private StudioRepository studioRepository;

    @InjectMocks
    private GameService service;

    @Test
    void createsGameForExistingStudio() {
        Studio studio = new Studio("Team Cherry", "Australia");
        Game game = new Game("Hollow Knight", 2017, studio);
        when(studioRepository.findById(1L)).thenReturn(Optional.of(studio));
        when(gameRepository.save(any(Game.class))).thenReturn(game);

        GameResponse response = service.create(
                new GameRequest(" Hollow Knight ", 2017, 1L)
        );

        assertThat(response.title()).isEqualTo("Hollow Knight");
        assertThat(response.studioName()).isEqualTo("Team Cherry");
        verify(gameRepository).save(any(Game.class));
    }

    @Test
    void rejectsGameForMissingStudio() {
        when(studioRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.create(
                new GameRequest("Hollow Knight", 2017, 99L)
        )).isInstanceOf(StudioNotFoundException.class);
    }

    @Test
    void rejectsMissingGame() {
        when(gameRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(99L))
                .hasMessage("Game not found: 99");
    }
}
