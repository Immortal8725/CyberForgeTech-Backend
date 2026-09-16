package com.cyberforgetech.workspace;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(schema = "workspace", name = "vault_secrets")
class VaultSecret {
  @Id
  private UUID id;

  @Column(name = "engagement_id", nullable = false)
  private UUID engagementId;

  @Column(nullable = false)
  private String name;

  @Column(name = "value_cipher", nullable = false)
  private String valueCipher;

  @Column(name = "created_at", nullable = false)
  private Instant createdAt;

  static VaultSecret store(UUID engagementId, String name, String valueCipher) {
    var secret = new VaultSecret();
    secret.id = UUID.randomUUID();
    secret.engagementId = engagementId;
    secret.name = name;
    secret.valueCipher = valueCipher;
    secret.createdAt = Instant.now();
    return secret;
  }

  UUID id() {
    return id;
  }

  String name() {
    return name;
  }

  Instant createdAt() {
    return createdAt;
  }
}
