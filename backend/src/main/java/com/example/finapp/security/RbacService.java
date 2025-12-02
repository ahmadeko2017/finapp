package com.example.finapp.security;

import com.example.finapp.config.RbacConfig;
import com.example.finapp.domain.enums.Role;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RbacService {
  private final RbacConfig rbacConfig;

  public boolean enabled() { return rbacConfig.isEnabled(); }

  public boolean hasRole(UserPrincipal p, Role... roles) {
    if (!enabled()) return true;
    for (Role r : roles) if (p.getRole() == r) return true;
    return false;
  }
}
