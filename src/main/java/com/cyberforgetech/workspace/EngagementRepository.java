package com.cyberforgetech.workspace;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

interface EngagementRepository extends JpaRepository<Engagement, UUID> {
  Optional<Engagement> findFirstByOrderByNameAsc();
}
