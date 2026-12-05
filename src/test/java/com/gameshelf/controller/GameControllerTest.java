package com.gameshelf.controller;

import com.gameshelf.dto.GameResponse;
import com.gameshelf.exception.ApiExceptionHandler;
import com.gameshelf.exception.StudioNotFoundException;
import com.gameshelf.service.GameService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class GameControllerTest {

    @Mock
    private GameService service;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(new GameController(service))
                .setControllerAdvice(new ApiExceptionHandler())
                .build();
    }

    @Test
    void createsGame() throws Exception {
        when(service.create(org.mockito.ArgumentMatchers.eq("demo"), any())).thenReturn(
                new GameResponse(1L, "Hollow Knight", 2017, 2L, "Team Cherry")
        );

        mockMvc.perform(post("/api/games")
                .principal(() -> "demo")
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {"title":"Hollow Knight","releaseYear":2017,"studioId":2}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Hollow Knight"))
                .andExpect(jsonPath("$.studioName").value("Team Cherry"));
    }

    @Test
    void rejectsGameForMissingStudio() throws Exception {
        when(service.create(org.mockito.ArgumentMatchers.eq("demo"), any()))
                .thenThrow(new StudioNotFoundException(99L));

        mockMvc.perform(post("/api/games")
                        .principal(() -> "demo")
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {"title":"Hollow Knight","releaseYear":2017,"studioId":99}
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Studio not found"));
    }
}
