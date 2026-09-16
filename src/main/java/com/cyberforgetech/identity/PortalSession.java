package com.cyberforgetech.identity;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(schema = "identity", name = "sessions")
class PortalSession {
  @Id
  private UUID id;

  @Column(name = "token_hash", nullable = false, unique = true)
  private String tokenHash;

  @Column(nullable = false)
  private String email;

  @Column(name = "created_at", nullable = false)
  private Instant createdAt;

  @Column(name = "expires_at", nullable = false)
  private Instant expiresAt;

  static PortalSession open(String tokenHash, String email, Instant expiresAt) {
    var session = new PortalSession();
    session.id = UUID.randomUUID();
    session.tokenHash = tokenHash;
    session.email = email;
    session.createdAt = Instant.now();
    session.expiresAt = expiresAt;
    return session;
  }

  UUID id() {
    return id;
  }

  String email() {
    return email;
  }

  Instant expiresAt() {
    return expiresAt;
  }

  boolean expired() {
    return Instant.now().isAfter(expiresAt);
  }
}
