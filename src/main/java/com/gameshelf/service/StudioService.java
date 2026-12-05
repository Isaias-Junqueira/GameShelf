package com.gameshelf.service;

import com.gameshelf.dto.StudioRequest;
import com.gameshelf.dto.StudioResponse;
import com.gameshelf.entity.AppUser;
import com.gameshelf.entity.Studio;
import com.gameshelf.exception.StudioNotFoundException;
import com.gameshelf.repository.AppUserRepository;
import com.gameshelf.repository.StudioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.List;

@Service
public class StudioService {

    private final StudioRepository repository;
    private final AppUserRepository userRepository;

    public StudioService(StudioRepository repository, AppUserRepository userRepository) {
        this.repository = repository;
        this.userRepository = userRepository;
    }

    @Transactional
    public StudioResponse create(String username, StudioRequest request) {
        AppUser owner = findOwner(username);
        Studio studio = repository.save(new Studio(
                request.name().trim(),
                request.country().trim(),
                owner
        ));
        return StudioResponse.from(studio);
    }

    @Transactional(readOnly = true)
    public List<StudioResponse> findAll(String username) {
        return repository.findAllByOwnerUsernameOrderByNameAsc(username)
                .stream()
                .map(StudioResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public StudioResponse findById(String username, Long id) {
        return StudioResponse.from(findStudio(username, id));
    }

    @Transactional
    public StudioResponse update(String username, Long id, StudioRequest request) {
        Studio studio = findStudio(username, id);
        studio.update(request.name().trim(), request.country().trim());
        return StudioResponse.from(repository.save(studio));
    }

    @Transactional
    public void delete(String username, Long id) {
        Studio studio = findStudio(username, id);
        repository.delete(studio);
    }

    private Studio findStudio(String username, Long id) {
        return repository.findByIdAndOwnerUsername(id, username)
                .orElseThrow(() -> new StudioNotFoundException(id));
    }

    private AppUser findOwner(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException(username));
    }
}
