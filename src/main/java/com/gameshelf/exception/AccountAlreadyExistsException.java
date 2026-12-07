package com.gameshelf.exception;

public class AccountAlreadyExistsException extends RuntimeException {

    public AccountAlreadyExistsException() {
        super("An account already uses that username or email address");
    }
}
