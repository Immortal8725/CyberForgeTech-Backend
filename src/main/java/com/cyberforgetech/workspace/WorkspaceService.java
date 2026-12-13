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
  private final ActivityRepository activities;
  private final VaultCrypto crypto;

  WorkspaceService(
      PortalAuth auth,
      EngagementRepository engagements,
      MilestoneRepository milestones,
      TicketRepository tickets,
      VaultSecretRepository vault,
      ActivityRepository activities,
      VaultCrypto crypto) {
    this.auth = auth;
    this.engagements = engagements;
    this.milestones = milestones;
    this.tickets = tickets;
    this.vault = vault;
    this.activities = activities;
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
    activities.save(Activity.of(engagement.id(), "milestone", "Discovery locked reached 100%"));
    activities.save(Activity.of(engagement.id(), "milestone", "Domain model advanced to 80%"));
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
            .toList(),
        activities.findByEngagementIdOrderByCreatedAtDesc(engagement.id()).stream()
            .map(item -> new ActivityView(item.type(), item.message(), item.createdAt()))
            .toList());
  }

  @Transactional
  MilestoneView updateProgress(String rawToken, String milestoneName, int progress, String note) {
    requireSession(rawToken);
    if (progress < 0 || progress > 100) {
      throw new ApiException(HttpStatus.BAD_REQUEST, "Progress must be between 0 and 100.");
    }
    var engagement = requireEngagement();
    var milestone = milestones.findByEngagementIdOrderBySortOrderAsc(engagement.id()).stream()
        .filter(m -> m.name().equalsIgnoreCase(milestoneName.trim()))
        .findFirst()
        .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Milestone not found."));
    var old = milestone.progress();
    var trimmedNote = note == null ? "" : note.trim();
    if (old == progress && trimmedNote.isEmpty()) {
      return new MilestoneView(milestone.name(), progress);
    }
    if (old != progress) {
      milestone.updateProgress(progress);
      milestones.save(milestone);
    }
    var message = trimmedNote.isEmpty()
        ? milestone.name() + " moved from " + old + "% to " + progress + "%"
        : milestone.name() + " is now " + progress + "%. " + trimmedNote;
    activities.save(Activity.of(engagement.id(), "milestone", message));
    return new MilestoneView(milestone.name(), progress);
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
    activities.save(Activity.of(engagement.id(), "ticket", "New ticket opened: " + trimmed));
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
      List<SecretView> secrets,
      List<ActivityView> activities) {}

  record MilestoneView(String name, int progress) {}

  record TicketView(String id, String title, String status) {}

  record SecretView(UUID id, String name, Instant createdAt) {}

  record ActivityView(String type, String message, Instant createdAt) {}
}
