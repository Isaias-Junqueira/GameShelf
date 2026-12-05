package com.gameshelf.repository;

import com.gameshelf.entity.Game;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface GameRepository extends JpaRepository<Game, Long> {

    List<Game> findAllByOwnerUsernameOrderByTitleAsc(String username);

    Optional<Game> findByIdAndOwnerUsername(Long id, String username);
}
