package com.cyberforgetech.workspace;

import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(schema = "workspace", name = "milestones")
class Milestone {
  @Id
  private UUID id;

  @Column(name = "engagement_id", nullable = false)
  private UUID engagementId;

  @Column(nullable = false)
  private String name;

  @Column(nullable = false)
  private int progress;

  @Column(name = "sort_order", nullable = false)
  private int sortOrder;

  static Milestone of(UUID engagementId, String name, int progress, int sortOrder) {
    var milestone = new Milestone();
    milestone.id = UUID.randomUUID();
    milestone.engagementId = engagementId;
    milestone.name = name;
    milestone.progress = progress;
    milestone.sortOrder = sortOrder;
    return milestone;
  }

  String name() {
    return name;
  }

  int progress() {
    return progress;
  }

  void updateProgress(int progress) {
    this.progress = progress;
  }

  int sortOrder() {
    return sortOrder;
  }
}
