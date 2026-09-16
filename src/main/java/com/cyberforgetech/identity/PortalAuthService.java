package com.cyberforgetech.identity;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.HexFormat;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cyberforgetech.ApiException;

@Service
class PortalAuthService implements PortalAuth {
  private static final SecureRandom RANDOM = new SecureRandom();

  private final PortalSessionRepository sessions;
  private final String portalPassword;

  PortalAuthService(
      PortalSessionRepository sessions, @Value("${cft.portal.password}") String portalPassword) {
    this.sessions = sessions;
    this.portalPassword = portalPassword;
  }

  @Override
  @Transactional
  public SessionInfo login(String email, String password) {
    var normalized = email == null ? "" : email.trim().toLowerCase();
    if (!normalized.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
      throw new ApiException(HttpStatus.BAD_REQUEST, "A valid work email is required.");
    }
    if (password == null || !password.equals(portalPassword)) {
      throw new ApiException(HttpStatus.UNAUTHORIZED, "Use password forge-demo, or open the demo workspace.");
    }
    var raw = new byte[32];
    RANDOM.nextBytes(raw);
    var token = HexFormat.of().formatHex(raw);
    var expires = Instant.now().plus(Duration.ofDays(1));
    var session = sessions.save(PortalSession.open(hash(token), normalized, expires));
    return new SessionInfo(session.id(), normalized, expires, token);
  }

  @Override
  @Transactional(readOnly = true)
  public Optional<SessionInfo> resolve(String rawToken) {
    if (rawToken == null || rawToken.isBlank()) {
      return Optional.empty();
    }
    return sessions
        .findByTokenHash(hash(rawToken))
        .filter(session -> !session.expired())
        .map(session -> new SessionInfo(session.id(), session.email(), session.expiresAt(), null));
  }

  @Override
  @Transactional
  public void logout(String rawToken) {
    if (rawToken == null || rawToken.isBlank()) {
      return;
    }
    sessions.findByTokenHash(hash(rawToken)).ifPresent(sessions::delete);
  }

  private static String hash(String raw) {
    try {
      var digest = MessageDigest.getInstance("SHA-256");
      return HexFormat.of().formatHex(digest.digest(raw.getBytes(StandardCharsets.UTF_8)));
    } catch (Exception ex) {
      throw new IllegalStateException(ex);
    }
  }
}
