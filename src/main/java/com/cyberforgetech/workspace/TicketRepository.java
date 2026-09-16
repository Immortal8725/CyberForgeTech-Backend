package com.cyberforgetech.workspace;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

interface TicketRepository extends JpaRepository<Ticket, UUID> {
  List<Ticket> findByEngagementIdOrderByCreatedAtDesc(UUID engagementId);

  long countByEngagementId(UUID engagementId);
}
