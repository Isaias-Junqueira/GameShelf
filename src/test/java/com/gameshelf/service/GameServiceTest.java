package com.gameshelf.service;

import com.gameshelf.dto.GameRequest;
import com.gameshelf.dto.GameResponse;
import com.gameshelf.entity.AppUser;
import com.gameshelf.entity.Game;
import com.gameshelf.entity.Studio;
import com.gameshelf.exception.StudioNotFoundException;
import com.gameshelf.repository.AppUserRepository;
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

    @Mock
    private AppUserRepository userRepository;

    @InjectMocks
    private GameService service;

    @Test
    void createsGameForExistingStudio() {
        AppUser owner = new AppUser("demo", "hash");
        Studio studio = new Studio("Team Cherry", "Australia", owner);
        Game game = new Game("Hollow Knight", 2017, studio, owner);
        when(userRepository.findByUsername("demo")).thenReturn(Optional.of(owner));
        when(studioRepository.findByIdAndOwnerUsername(1L, "demo")).thenReturn(Optional.of(studio));
        when(gameRepository.save(any(Game.class))).thenReturn(game);

        GameResponse response = service.create(
                "demo",
                new GameRequest(" Hollow Knight ", 2017, 1L)
        );

        assertThat(response.title()).isEqualTo("Hollow Knight");
        assertThat(response.studioName()).isEqualTo("Team Cherry");
        verify(gameRepository).save(any(Game.class));
    }

    @Test
    void rejectsGameForMissingStudio() {
        AppUser owner = new AppUser("demo", "hash");
        when(userRepository.findByUsername("demo")).thenReturn(Optional.of(owner));
        when(studioRepository.findByIdAndOwnerUsername(99L, "demo")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.create(
                "demo",
                new GameRequest("Hollow Knight", 2017, 99L)
        )).isInstanceOf(StudioNotFoundException.class);
    }

    @Test
    void rejectsMissingGame() {
        when(gameRepository.findByIdAndOwnerUsername(99L, "demo")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById("demo", 99L))
                .hasMessage("Game not found: 99");
    }
}
