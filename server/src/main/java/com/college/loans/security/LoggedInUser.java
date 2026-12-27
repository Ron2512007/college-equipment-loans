package com.college.loans.security;

import com.college.loans.entity.Role;
import com.college.loans.entity.User;
import java.util.Collection;
import java.util.List;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

/** What Spring Security remembers about the logged-in user. Controllers get it with @AuthenticationPrincipal. */
public record LoggedInUser(Long id, String email, String passwordHash, String fullName, Role role)
        implements UserDetails {

    public static LoggedInUser from(User user) {
        return new LoggedInUser(user.getId(), user.getEmail(), user.getPasswordHash(), user.getFullName(), user.getRole());
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + role));
    }

    @Override
    public String getPassword() {
        return passwordHash;
    }

    @Override
    public String getUsername() {
        return email;
    }

    /** Keeps the password hash out of the log files. */
    @Override
    public String toString() {
        return email + " (" + role + ")";
    }
}
