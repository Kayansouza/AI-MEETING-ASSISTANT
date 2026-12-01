package com.meetingassistant.identity.adapter.out.persistence;

import com.meetingassistant.identity.adapter.out.persistence.entity.UserEntity;
import com.meetingassistant.identity.adapter.out.persistence.repository.JpaUserRepository;
import com.meetingassistant.identity.application.port.out.UserAccountRepository;
import com.meetingassistant.identity.domain.AccountUser;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public class UserPersistenceAdapter implements UserAccountRepository {

    private final JpaUserRepository repository;

    public UserPersistenceAdapter(JpaUserRepository repository) {
        this.repository = repository;
    }

    @Override
    public AccountUser save(AccountUser user) {
        UserEntity entity = new UserEntity(user.id(), user.email(), user.passwordHash(), user.role(),
                user.enabled(), user.createdAt(), user.emailVerified(), user.emailVerifiedAt());
        return toDomain(repository.saveAndFlush(entity));
    }

    @Override
    public Optional<AccountUser> findById(UUID id) {
        return repository.findById(id).map(UserPersistenceAdapter::toDomain);
    }

    @Override
    public Optional<AccountUser> findByEmail(String email) {
        return repository.findByEmail(email).map(UserPersistenceAdapter::toDomain);
    }

    @Override
    public Optional<AccountUser> findByEmailForUpdate(String email) {
        return repository.findByEmailForUpdate(email).map(UserPersistenceAdapter::toDomain);
    }

    @Override
    public boolean existsByEmail(String email) {
        return repository.existsByEmail(email);
    }

    private static AccountUser toDomain(UserEntity entity) {
        return new AccountUser(entity.getId(), entity.getEmail(), entity.getPasswordHash(), entity.getRole(),
                entity.isEnabled(), entity.getCreatedAt(), entity.isEmailVerified(), entity.getEmailVerifiedAt());
    }
}
