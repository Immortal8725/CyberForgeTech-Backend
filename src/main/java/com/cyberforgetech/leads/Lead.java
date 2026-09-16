package com.cyberforgetech.leads;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(schema = "leads", name = "submissions")
class Lead {
  @Id
  private UUID id;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private LeadKind kind;

  @Column(name = "created_at", nullable = false)
  private Instant createdAt;

  @Column(nullable = false)
  private String email;

  @Column(nullable = false)
  private String name;

  private String company;
  private String industry;
  private String bottleneck;
  private String notes;
  private String slot;

  @JdbcTypeCode(SqlTypes.JSON)
  @Column(columnDefinition = "jsonb")
  private Map<String, Object> estimate;

  static Lead create(
      LeadKind kind,
      String email,
      String name,
      String company,
      String industry,
      String bottleneck,
      String notes,
      String slot,
      Map<String, Object> estimate) {
    var lead = new Lead();
    lead.id = UUID.randomUUID();
    lead.kind = kind;
    lead.createdAt = Instant.now();
    lead.email = email;
    lead.name = name;
    lead.company = blankToNull(company);
    lead.industry = blankToNull(industry);
    lead.bottleneck = blankToNull(bottleneck);
    lead.notes = blankToNull(notes);
    lead.slot = blankToNull(slot);
    lead.estimate = estimate;
    return lead;
  }

  private static String blankToNull(String value) {
    if (value == null) {
      return null;
    }
    var trimmed = value.trim();
    return trimmed.isEmpty() ? null : trimmed;
  }

  UUID id() {
    return id;
  }

  LeadKind kind() {
    return kind;
  }

  Instant createdAt() {
    return createdAt;
  }
}
