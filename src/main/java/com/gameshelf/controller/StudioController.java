package com.gameshelf.controller;

import com.gameshelf.dto.StudioRequest;
import com.gameshelf.dto.StudioResponse;
import com.gameshelf.service.StudioService;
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
import java.security.Principal;

import java.util.List;

@RestController
@RequestMapping("/api/studios")
public class StudioController {

    private final StudioService service;

    public StudioController(StudioService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public StudioResponse create(
            @Valid @RequestBody StudioRequest request,
            Principal principal
    ) {
        return service.create(principal.getName(), request);
    }

    @GetMapping
    public List<StudioResponse> findAll(Principal principal) {
        return service.findAll(principal.getName());
    }

    @GetMapping("/{id}")
    public StudioResponse findById(@PathVariable Long id, Principal principal) {
        return service.findById(principal.getName(), id);
    }

    @PutMapping("/{id}")
    public StudioResponse update(
            @PathVariable Long id,
            @Valid @RequestBody StudioRequest request,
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
