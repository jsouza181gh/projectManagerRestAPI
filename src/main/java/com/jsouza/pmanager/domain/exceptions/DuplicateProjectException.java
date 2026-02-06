package com.jsouza.pmanager.domain.exceptions;

import com.jsouza.pmanager.infrastructure.exception.RequestException;

public class DuplicateProjectException extends RequestException {

    public DuplicateProjectException(String nome) {
        super("ProjectDuplicate", "A project with the name already exists: " + nome);
    }
}
