package com.gameshelf.dto;

import com.gameshelf.entity.Studio;

public record StudioResponse(Long id, String name, String country) {

    public static StudioResponse from(Studio studio) {
        return new StudioResponse(studio.getId(), studio.getName(), studio.getCountry());
    }
}
