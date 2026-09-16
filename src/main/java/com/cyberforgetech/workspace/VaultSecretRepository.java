package com.cyberforgetech.workspace;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

interface VaultSecretRepository extends JpaRepository<VaultSecret, UUID> {
  List<VaultSecret> findByEngagementIdOrderByCreatedAtDesc(UUID engagementId);
}
