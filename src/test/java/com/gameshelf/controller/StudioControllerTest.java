package com.gameshelf.controller;

import com.gameshelf.dto.StudioResponse;
import com.gameshelf.exception.ApiExceptionHandler;
import com.gameshelf.exception.StudioNotFoundException;
import com.gameshelf.service.StudioService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class StudioControllerTest {

    @Mock
    private StudioService service;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(new StudioController(service))
                .setControllerAdvice(new ApiExceptionHandler())
                .build();
    }

    @Test
    void listsStudios() throws Exception {
        when(service.findAll("demo")).thenReturn(List.of(
                new StudioResponse(1L, "Nintendo", "Japan")
        ));

        mockMvc.perform(get("/api/studios").principal(() -> "demo"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Nintendo"));
    }

    @Test
    void createsStudio() throws Exception {
        when(service.create(org.mockito.ArgumentMatchers.eq("demo"),
                org.mockito.ArgumentMatchers.any()))
                .thenReturn(new StudioResponse(1L, "Nintendo", "Japan"));

        mockMvc.perform(post("/api/studios")
                .principal(() -> "demo")
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {"name":"Nintendo","country":"Japan"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(content().contentTypeCompatibleWith(APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Nintendo"));
    }

    @Test
    void returnsProblemDetailForMissingStudio() throws Exception {
        when(service.findById("demo", 99L))
                .thenThrow(new StudioNotFoundException(99L));

        mockMvc.perform(get("/api/studios/99").principal(() -> "demo"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Studio not found"))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.type")
                        .value("https://gameshelf.dev/problems/studio-not-found"));
    }

    @Test
    void rejectsInvalidStudioRequest() throws Exception {
        mockMvc.perform(post("/api/studios")
                        .principal(() -> "demo")
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {"name":"","country":""}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation error"))
                .andExpect(jsonPath("$.fields.name")
                        .value("name is required"));
    }

    @Test
    void updatesStudio() throws Exception {
        when(service.update(org.mockito.ArgumentMatchers.eq("demo"),
                org.mockito.ArgumentMatchers.eq(1L),
                org.mockito.ArgumentMatchers.any()))
                .thenReturn(new StudioResponse(1L, "Nintendo Updated", "Japan"));

        mockMvc.perform(put("/api/studios/1")
                .principal(() -> "demo")
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {"name":"Nintendo Updated","country":"Japan"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Nintendo Updated"));
    }

    @Test
    void deletesStudio() throws Exception {
        mockMvc.perform(delete("/api/studios/1").principal(() -> "demo"))
                .andExpect(status().isNoContent());
    }
}
