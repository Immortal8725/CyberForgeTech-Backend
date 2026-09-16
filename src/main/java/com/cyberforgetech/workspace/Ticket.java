package com.cyberforgetech.workspace;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(schema = "workspace", name = "tickets")
class Ticket {
  @Id
  private UUID id;

  @Column(name = "engagement_id", nullable = false)
  private UUID engagementId;

  @Column(name = "public_ref", nullable = false)
  private String publicRef;

  @Column(nullable = false)
  private String title;

  @Column(nullable = false)
  private String status;

  @Column(name = "created_at", nullable = false)
  private Instant createdAt;

  static Ticket open(UUID engagementId, String publicRef, String title, String status) {
    var ticket = new Ticket();
    ticket.id = UUID.randomUUID();
    ticket.engagementId = engagementId;
    ticket.publicRef = publicRef;
    ticket.title = title;
    ticket.status = status;
    ticket.createdAt = Instant.now();
    return ticket;
  }

  String publicRef() {
    return publicRef;
  }

  String title() {
    return title;
  }

  String status() {
    return status;
  }
}
