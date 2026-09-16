package com.cyberforgetech.workspace;

import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(schema = "workspace", name = "engagements")
class Engagement {
  @Id
  private UUID id;

  @Column(nullable = false)
  private String name;

  static Engagement named(String name) {
    var engagement = new Engagement();
    engagement.id = UUID.randomUUID();
    engagement.name = name;
    return engagement;
  }

  UUID id() {
    return id;
  }

  String name() {
    return name;
  }
}
