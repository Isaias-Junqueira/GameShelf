package com.gameshelf.controller;

import com.gameshelf.dto.GameRequest;
import com.gameshelf.dto.GameResponse;
import com.gameshelf.service.GameService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.security.Principal;

@RestController
@RequestMapping("/api/games")
public class GameController {

    private final GameService service;

    public GameController(GameService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public GameResponse create(
            @Valid @RequestBody GameRequest request,
            Principal principal
    ) {
        return service.create(principal.getName(), request);
    }

    @GetMapping
    public List<GameResponse> findAll(Principal principal) {
        return service.findAll(principal.getName());
    }

    @GetMapping("/{id}")
    public GameResponse findById(@PathVariable Long id, Principal principal) {
        return service.findById(principal.getName(), id);
    }

    @PutMapping("/{id}")
    public GameResponse update(
            @PathVariable Long id,
            @Valid @RequestBody GameRequest request,
            Principal principal
    ) {
        return service.update(principal.getName(), id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id, Principal principal) {
        service.delete(principal.getName(), id);
    }
}
