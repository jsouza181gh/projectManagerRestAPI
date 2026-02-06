package com.jsouza.pmanager.domain.exceptions;

import com.jsouza.pmanager.infrastructure.exception.RequestException;

public class ApiKeyExpiredException extends RequestException {

    public ApiKeyExpiredException(String apiKeyId) {
        super("ExpiredApiKey", "The API key is expired: " + apiKeyId);
    }
}
