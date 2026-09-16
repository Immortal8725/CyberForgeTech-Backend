package com.cyberforgetech.identity;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

interface PortalSessionRepository extends JpaRepository<PortalSession, UUID> {
  Optional<PortalSession> findByTokenHash(String tokenHash);
}
