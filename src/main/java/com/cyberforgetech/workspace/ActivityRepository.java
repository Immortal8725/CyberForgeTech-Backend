package com.cyberforgetech.workspace;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

interface ActivityRepository extends JpaRepository<Activity, UUID> {
  List<Activity> findByEngagementIdOrderByCreatedAtDesc(UUID engagementId);
}
