package com.cyberforgetech.workspace;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cyberforgetech.ApiException;
import com.cyberforgetech.identity.PortalAuth;
import com.cyberforgetech.identity.SessionInfo;

@Service
class WorkspaceService implements ApplicationRunner {
  private final PortalAuth auth;
  private final EngagementRepository engagements;
  private final MilestoneRepository milestones;
  private final TicketRepository tickets;
  private final VaultSecretRepository vault;
  private final VaultCrypto crypto;

  WorkspaceService(
      PortalAuth auth,
      EngagementRepository engagements,
      MilestoneRepository milestones,
      TicketRepository tickets,
      VaultSecretRepository vault,
      VaultCrypto crypto) {
    this.auth = auth;
    this.engagements = engagements;
    this.milestones = milestones;
    this.tickets = tickets;
    this.vault = vault;
    this.crypto = crypto;
  }

  @Override
  @Transactional
  public void run(ApplicationArguments args) {
    if (engagements.count() > 0) {
      return;
    }
    var engagement = engagements.save(Engagement.named("Regional clinic network"));
    milestones.saveAll(
        List.of(
            Milestone.of(engagement.id(), "Discovery locked", 100, 0),
            Milestone.of(engagement.id(), "Domain model", 80, 1),
            Milestone.of(engagement.id(), "Pilot environment", 45, 2),
            Milestone.of(engagement.id(), "Production cutover", 10, 3)));
    tickets.save(Ticket.open(engagement.id(), "T-18", "Export weekly exception CSV", "In progress"));
    tickets.save(Ticket.open(engagement.id(), "T-21", "SSO for clinic managers", "Queued"));
  }

  @Transactional(readOnly = true)
  WorkspaceView load(String rawToken) {
    var session = requireSession(rawToken);
    var engagement = requireEngagement();
    return new WorkspaceView(
        engagement.name(),
        session.email(),
        milestones.findByEngagementIdOrderBySortOrderAsc(engagement.id()).stream()
            .map(item -> new MilestoneView(item.name(), item.progress()))
            .toList(),
        tickets.findByEngagementIdOrderByCreatedAtDesc(engagement.id()).stream()
            .map(item -> new TicketView(item.publicRef(), item.title(), item.status()))
            .toList(),
        vault.findByEngagementIdOrderByCreatedAtDesc(engagement.id()).stream()
            .map(item -> new SecretView(item.id(), item.name(), item.createdAt()))
            .toList());
  }

  @Transactional
  TicketView addTicket(String rawToken, String title) {
    requireSession(rawToken);
    var trimmed = title == null ? "" : title.trim();
    if (trimmed.isEmpty()) {
      throw new ApiException(HttpStatus.BAD_REQUEST, "Ticket title is required.");
    }
    var engagement = requireEngagement();
    var ref = "T-" + (30 + tickets.countByEngagementId(engagement.id()));
    var saved = tickets.save(Ticket.open(engagement.id(), ref, trimmed, "Queued"));
    return new TicketView(saved.publicRef(), saved.title(), saved.status());
  }

  @Transactional
  SecretView addSecret(String rawToken, String name, String value) {
    requireSession(rawToken);
    var secretName = name == null ? "" : name.trim();
    if (secretName.isEmpty()) {
      throw new ApiException(HttpStatus.BAD_REQUEST, "Secret name is required.");
    }
    if (value == null || value.isBlank()) {
      throw new ApiException(HttpStatus.BAD_REQUEST, "Secret value is required.");
    }
    var engagement = requireEngagement();
    var saved = vault.save(VaultSecret.store(engagement.id(), secretName, crypto.encrypt(value)));
    return new SecretView(saved.id(), saved.name(), saved.createdAt());
  }

  private SessionInfo requireSession(String rawToken) {
    return auth.resolve(rawToken)
        .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Sign in to open the workspace."));
  }

  private Engagement requireEngagement() {
    return engagements
        .findFirstByOrderByNameAsc()
        .orElseThrow(() -> new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "Workspace is not provisioned."));
  }

  record WorkspaceView(
      String engagement,
      String email,
      List<MilestoneView> milestones,
      List<TicketView> tickets,
      List<SecretView> secrets) {}

  record MilestoneView(String name, int progress) {}

  record TicketView(String id, String title, String status) {}

  record SecretView(UUID id, String name, Instant createdAt) {}
}
