package com.jsouza.pmanager.infrastructure.security;

import com.jsouza.pmanager.domain.applicationservice.ApiKeyService;
import com.jsouza.pmanager.domain.exceptions.ApiKeyExpiredException;
import com.jsouza.pmanager.domain.exceptions.ApiKeyNotFoundException;
import com.jsouza.pmanager.infrastructure.config.AppConfigProperties;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.util.Objects;

@Service
@RequiredArgsConstructor
public class AuthenticationService {

    private final ApiKeyService apiKeyService;
    private final AppConfigProperties props;

    private final static String AUTH_TOKEN_HEADER_NAME = "x-api-key";

    public Authentication getAuthentication (HttpServletRequest request) {
        String apiKey = request.getHeader(AUTH_TOKEN_HEADER_NAME);

        if (!Objects.equals(apiKey, props.getSecurity().getMasterApiKey())) {
            try {
                apiKeyService.validateApiKey(apiKey);
            } catch (ApiKeyNotFoundException | ApiKeyExpiredException e) {
                throw new BadCredentialsException("Invalid api key: " + apiKey, e);
            }
        }

        return new ApiKeyAuthenticationToken(apiKey);
    }

}
