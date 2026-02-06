package com.jsouza.pmanager.domain.exceptions;

import com.jsouza.pmanager.infrastructure.exception.RequestException;

public class ApiKeyNotFoundException extends RequestException {

    public ApiKeyNotFoundException(String apiKeyId) {
        super("ApiKeyNotFound", "The API key was not found: " + apiKeyId);
    }
}
