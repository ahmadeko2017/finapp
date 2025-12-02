package com.example.finapp.security;

import com.example.finapp.domain.entity.User;
import com.example.finapp.domain.enums.Role;
import lombok.Getter;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

@Getter
public class UserPrincipal implements UserDetails {
  private final Long id;
  private final String email;
  private final String passwordHash;
  private final Role role;
  private final boolean active;

  public UserPrincipal(User u) {
    this.id = u.getId();
    this.email = u.getEmail();
    this.passwordHash = u.getPasswordHash();
    this.role = u.getRole();
    this.active = u.getStatus().name().equals("ACTIVE");
  }

  @Override
  public Collection<SimpleGrantedAuthority> getAuthorities() {
    return List.of(new SimpleGrantedAuthority("ROLE_" + role.name()));
  }

  @Override public String getPassword() { return passwordHash; }
  @Override public String getUsername() { return email; }
  @Override public boolean isAccountNonExpired() { return true; }
  @Override public boolean isAccountNonLocked() { return active; }
  @Override public boolean isCredentialsNonExpired() { return true; }
  @Override public boolean isEnabled() { return active; }
}
