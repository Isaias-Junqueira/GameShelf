package com.gameshelf.exception;

public class StudioNotFoundException extends RuntimeException {

    public StudioNotFoundException(Long id) {
        super("Studio not found: " + id);
    }
}
