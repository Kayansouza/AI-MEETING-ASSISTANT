package com.meetingassistant.identity.application.port.out;

import com.meetingassistant.identity.domain.AccountUser;

public interface AccessTokenIssuer {

    String issue(AccountUser user);
}
