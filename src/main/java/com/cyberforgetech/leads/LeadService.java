package com.cyberforgetech.leads;

import java.util.Map;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cyberforgetech.ApiException;

@Service
class LeadService {
  private final LeadRepository leads;

  LeadService(LeadRepository leads) {
    this.leads = leads;
  }

  @Transactional
  UUID capture(LeadCaptureRequest request) {
    var email = request.email() == null ? "" : request.email().trim();
    var name = request.name() == null ? "" : request.name().trim();
    if (name.isEmpty()) {
      throw new ApiException(HttpStatus.BAD_REQUEST, "Name is required.");
    }
    if (!email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
      throw new ApiException(HttpStatus.BAD_REQUEST, "A valid work email is required.");
    }
    LeadKind kind;
    try {
      kind = LeadKind.valueOf(request.kind());
    } catch (Exception ex) {
      throw new ApiException(HttpStatus.BAD_REQUEST, "Unknown request type.");
    }
    var saved =
        leads.save(
            Lead.create(
                kind,
                email,
                name,
                request.company(),
                request.industry(),
                request.bottleneck(),
                request.notes(),
                request.slot(),
                request.estimate()));
    return saved.id();
  }

  record LeadCaptureRequest(
      String kind,
      String email,
      String name,
      String company,
      String industry,
      String bottleneck,
      String notes,
      String slot,
      Map<String, Object> estimate) {}
}
