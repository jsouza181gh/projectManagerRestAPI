package com.jsouza.pmanager.domain.exceptions;

import com.jsouza.pmanager.infrastructure.exception.RequestException;

public class MemberNotFoundException extends RequestException {

    public MemberNotFoundException(String memberId) {
        super("MemberNotFound", "Member not found: " + memberId);
    }
}
