package com.meetingassistant.identity.application.port.out;

import com.meetingassistant.identity.domain.AccountUser;

import java.util.Optional;
import java.util.UUID;

public interface UserAccountRepository {

    AccountUser save(AccountUser user);

    Optional<AccountUser> findById(UUID id);

    Optional<AccountUser> findByEmail(String email);

    Optional<AccountUser> findByEmailForUpdate(String email);

    boolean existsByEmail(String email);
}
