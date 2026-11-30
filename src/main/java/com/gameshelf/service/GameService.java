package com.gameshelf.service;

import com.gameshelf.dto.GameRequest;
import com.gameshelf.dto.GameResponse;
import com.gameshelf.entity.Game;
import com.gameshelf.entity.Studio;
import com.gameshelf.exception.GameNotFoundException;
import com.gameshelf.exception.StudioNotFoundException;
import com.gameshelf.repository.GameRepository;
import com.gameshelf.repository.StudioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class GameService {

    private final GameRepository gameRepository;
    private final StudioRepository studioRepository;

    public GameService(
            GameRepository gameRepository,
            StudioRepository studioRepository
    ) {
        this.gameRepository = gameRepository;
        this.studioRepository = studioRepository;
    }

    @Transactional
    public GameResponse create(GameRequest request) {
        Studio studio = findStudio(request.studioId());
        Game game = new Game(
                request.title().trim(),
                request.releaseYear(),
                studio
        );
        return GameResponse.from(gameRepository.save(game));
    }

    @Transactional(readOnly = true)
    public List<GameResponse> findAll() {
        return gameRepository.findAll()
                .stream()
                .map(GameResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public GameResponse findById(Long id) {
        return GameResponse.from(findGame(id));
    }

    @Transactional
    public GameResponse update(Long id, GameRequest request) {
        Game game = findGame(id);
        Studio studio = findStudio(request.studioId());
        game.update(request.title().trim(), request.releaseYear(), studio);
        return GameResponse.from(gameRepository.save(game));
    }

    @Transactional
    public void delete(Long id) {
        gameRepository.delete(findGame(id));
    }

    private Game findGame(Long id) {
        return gameRepository.findById(id)
                .orElseThrow(() -> new GameNotFoundException(id));
    }

    private Studio findStudio(Long id) {
        return studioRepository.findById(id)
                .orElseThrow(() -> new StudioNotFoundException(id));
    }
}
