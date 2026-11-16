package com.gameshelf.service;

import com.gameshelf.dto.StudioRequest;
import com.gameshelf.dto.StudioResponse;
import com.gameshelf.entity.Studio;
import com.gameshelf.exception.StudioNotFoundException;
import com.gameshelf.repository.StudioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class StudioService {

    private final StudioRepository repository;

    public StudioService(StudioRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public StudioResponse create(StudioRequest request) {
        Studio studio = repository.save(new Studio(request.name().trim(), request.country().trim()));
        return StudioResponse.from(studio);
    }

    @Transactional(readOnly = true)
    public List<StudioResponse> findAll() {
        return repository.findAll().stream().map(StudioResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public StudioResponse findById(Long id) {
        return StudioResponse.from(findStudio(id));
    }

    @Transactional
    public StudioResponse update(Long id, StudioRequest request) {
        Studio studio = findStudio(id);
        studio.update(request.name().trim(), request.country().trim());
        return StudioResponse.from(repository.save(studio));
    }

    @Transactional
    public void delete(Long id) {
        Studio studio = findStudio(id);
        repository.delete(studio);
    }

    private Studio findStudio(Long id) {
        return repository.findById(id).orElseThrow(() -> new StudioNotFoundException(id));
    }
}
