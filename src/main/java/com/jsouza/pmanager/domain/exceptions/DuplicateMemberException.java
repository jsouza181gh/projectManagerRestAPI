package com.jsouza.pmanager.domain.exceptions;

import com.jsouza.pmanager.infrastructure.exception.RequestException;

public class DuplicateMemberException extends RequestException {

    public DuplicateMemberException(String email) {
        super("MemberDuplicate", "A member with the email already exists: " + email);
    }
}
