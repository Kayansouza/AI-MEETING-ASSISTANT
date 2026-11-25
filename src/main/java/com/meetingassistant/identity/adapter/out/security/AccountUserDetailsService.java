package com.meetingassistant.identity.adapter.out.security;

import com.meetingassistant.identity.adapter.out.persistence.repository.JpaUserRepository;
import com.meetingassistant.identity.domain.AccountUser;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
public class AccountUserDetailsService implements UserDetailsService {

    private final JpaUserRepository users;

    public AccountUserDetailsService(JpaUserRepository users) {
        this.users = users;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        AccountUser user = users.findByEmail(email.trim().toLowerCase(Locale.ROOT))
                .map(entity -> new AccountUser(entity.getId(), entity.getEmail(), entity.getPasswordHash(),
                        entity.getRole(), entity.isEnabled(), entity.getCreatedAt()))
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
        return new UserPrincipal(user.id(), user.email(), user.passwordHash(), user.role(), user.enabled());
    }
}
