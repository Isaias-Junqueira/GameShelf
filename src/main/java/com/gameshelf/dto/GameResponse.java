package com.gameshelf.dto;

import com.gameshelf.entity.Game;

public record GameResponse(
        Long id,
        String title,
        Integer releaseYear,
        Long studioId,
        String studioName
) {

    public static GameResponse from(Game game) {
        return new GameResponse(
                game.getId(),
                game.getTitle(),
                game.getReleaseYear(),
                game.getStudio().getId(),
                game.getStudio().getName()
        );
    }
}
