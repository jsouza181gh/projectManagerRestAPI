package com.jsouza.pmanager.domain.exceptions;

import com.jsouza.pmanager.infrastructure.exception.RequestException;

public class ProjectNotFoundException extends RequestException {

    public ProjectNotFoundException (String projectId) {
        super("ProjectNotFound", "Project not found: " + projectId);
    }
}
