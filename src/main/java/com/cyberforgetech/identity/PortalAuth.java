package com.cyberforgetech.identity;

import java.util.Optional;

public interface PortalAuth {
  SessionInfo login(String email, String password);

  Optional<SessionInfo> resolve(String rawToken);

  void logout(String rawToken);
}
