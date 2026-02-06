package com.jsouza.pmanager.domain.exceptions;

import com.jsouza.pmanager.infrastructure.exception.RequestException;

public class InvalidProjectStatusException extends RequestException {

    public InvalidProjectStatusException(String statusStr) {
        super("InvalidProjectStatus", "Invalid project status: " + statusStr);
    }
}