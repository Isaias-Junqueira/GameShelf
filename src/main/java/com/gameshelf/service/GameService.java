package com.gameshelf.service;

import com.gameshelf.dto.GameRequest;
import com.gameshelf.dto.GameResponse;
import com.gameshelf.entity.AppUser;
import com.gameshelf.entity.Game;
import com.gameshelf.entity.Studio;
import com.gameshelf.exception.GameNotFoundException;
import com.gameshelf.exception.StudioNotFoundException;
import com.gameshelf.repository.GameRepository;
import com.gameshelf.repository.AppUserRepository;
import com.gameshelf.repository.StudioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.List;

@Service
public class GameService {

    private final GameRepository gameRepository;
    private final StudioRepository studioRepository;
    private final AppUserRepository userRepository;

    public GameService(
            GameRepository gameRepository,
            StudioRepository studioRepository,
            AppUserRepository userRepository
    ) {
        this.gameRepository = gameRepository;
        this.studioRepository = studioRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public GameResponse create(String username, GameRequest request) {
        AppUser owner = findOwner(username);
        Studio studio = findStudio(username, request.studioId());
        Game game = new Game(
                request.title().trim(),
                request.releaseYear(),
                studio,
                owner
        );
        return GameResponse.from(gameRepository.save(game));
    }

    @Transactional(readOnly = true)
    public List<GameResponse> findAll(String username) {
        return gameRepository.findAllByOwnerUsernameOrderByTitleAsc(username)
                .stream()
                .map(GameResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public GameResponse findById(String username, Long id) {
        return GameResponse.from(findGame(username, id));
    }

    @Transactional
    public GameResponse update(String username, Long id, GameRequest request) {
        Game game = findGame(username, id);
        Studio studio = findStudio(username, request.studioId());
        game.update(request.title().trim(), request.releaseYear(), studio);
        return GameResponse.from(gameRepository.save(game));
    }

    @Transactional
    public void delete(String username, Long id) {
        gameRepository.delete(findGame(username, id));
    }

    private Game findGame(String username, Long id) {
        return gameRepository.findByIdAndOwnerUsername(id, username)
                .orElseThrow(() -> new GameNotFoundException(id));
    }

    private Studio findStudio(String username, Long id) {
        return studioRepository.findByIdAndOwnerUsername(id, username)
                .orElseThrow(() -> new StudioNotFoundException(id));
    }

    private AppUser findOwner(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException(username));
    }
}
