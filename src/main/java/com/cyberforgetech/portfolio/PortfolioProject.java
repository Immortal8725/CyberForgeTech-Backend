package com.cyberforgetech.portfolio;

import java.time.Instant;
import java.util.Map;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(schema = "portfolio", name = "projects")
class PortfolioProject {
  @Id
  private String slug;

  @Column(nullable = false)
  private String kind;

  @Column(nullable = false)
  private String name;

  @Column(nullable = false)
  private boolean published;

  @Column(name = "sort_order", nullable = false)
  private int sortOrder;

  @Column(name = "updated_at", nullable = false)
  private Instant updatedAt;

  @JdbcTypeCode(SqlTypes.JSON)
  @Column(nullable = false, columnDefinition = "jsonb")
  private Map<String, Object> document;

  void update(
      String slug,
      String kind,
      String name,
      boolean published,
      int sortOrder,
      Map<String, Object> document) {
    this.slug = slug;
    this.kind = kind;
    this.name = name;
    this.published = published;
    this.sortOrder = sortOrder;
    this.updatedAt = Instant.now();
    this.document = document;
  }

  String slug() {
    return slug;
  }

  boolean published() {
    return published;
  }

  int sortOrder() {
    return sortOrder;
  }

  Map<String, Object> document() {
    return document;
  }
}
