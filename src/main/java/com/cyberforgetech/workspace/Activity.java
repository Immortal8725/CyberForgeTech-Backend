package com.cyberforgetech.workspace;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(schema = "workspace", name = "activities")
class Activity {
  @Id
  private UUID id;

  @Column(name = "engagement_id", nullable = false)
  private UUID engagementId;

  @Column(nullable = false)
  private String type;

  @Column(nullable = false)
  private String message;

  @Column(name = "created_at", nullable = false)
  private Instant createdAt;

  static Activity of(UUID engagementId, String type, String message) {
    var activity = new Activity();
    activity.id = UUID.randomUUID();
    activity.engagementId = engagementId;
    activity.type = type;
    activity.message = message;
    activity.createdAt = Instant.now();
    return activity;
  }

  UUID id() {
    return id;
  }

  String type() {
    return type;
  }

  String message() {
    return message;
  }

  Instant createdAt() {
    return createdAt;
  }
}
