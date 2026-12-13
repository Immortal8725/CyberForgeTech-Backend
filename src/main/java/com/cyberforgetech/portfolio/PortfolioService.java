package com.cyberforgetech.portfolio;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cyberforgetech.ApiException;
import com.cyberforgetech.identity.PortalAuth;

@Service
class PortfolioService {
  private static final String SLUG = "^[a-z0-9]+(?:-[a-z0-9]+)*$";

  private final PortalAuth auth;
  private final PortfolioProjectRepository projects;
  private final String editors;

  PortfolioService(
      PortalAuth auth,
      PortfolioProjectRepository projects,
      @Value("${cft.portfolio.editors}") String editors) {
    this.auth = auth;
    this.projects = projects;
    this.editors = editors;
  }

  @Transactional(readOnly = true)
  Map<String, Object> published() {
    var visible = new ArrayList<Map<String, Object>>();
    var hidden = new ArrayList<String>();
    for (var project : projects.findAllByOrderBySortOrderAscNameAsc()) {
      if (project.published()) {
        visible.add(project.document());
      } else {
        hidden.add(project.slug());
      }
    }
    return Map.of("projects", visible, "hidden", hidden);
  }

  @Transactional(readOnly = true)
  List<Map<String, Object>> manage(String rawToken) {
    requireEditor(rawToken);
    return projects.findAllByOrderBySortOrderAscNameAsc().stream()
        .map(PortfolioProject::document)
        .toList();
  }

  @Transactional
  Map<String, Object> save(String rawToken, String pathSlug, Map<String, Object> body) {
    requireEditor(rawToken);
    if (body == null) {
      throw new ApiException(HttpStatus.BAD_REQUEST, "Project details are required.");
    }
    var document = new LinkedHashMap<String, Object>(body);
    var slug = normalizeSlug(text(document.get("slug"), pathSlug));
    var currentSlug = normalizeSlug(pathSlug);
    if (slug.equals("studio") || slug.equals("manage") || slug.equals("access")) {
      throw new ApiException(HttpStatus.BAD_REQUEST, "That address is reserved.");
    }
    var kind = text(document.get("kind"), "");
    if (!kind.equals("product") && !kind.equals("client-work")) {
      throw new ApiException(HttpStatus.BAD_REQUEST, "Choose an in-house product or a project built for another business.");
    }
    var name = required(document, "name", "Project name");
    required(document, "summary", "Summary");
    required(document, "helps", "Who it helps");
    required(document, "liveUrl", "Live link");
    var cover = map(document.get("cover"), "Cover image");
    required(cover, "src", "Cover image link");
    required(cover, "alt", "Cover description");
    var steps = document.get("steps");
    if (steps != null && !(steps instanceof List<?>)) {
      throw new ApiException(HttpStatus.BAD_REQUEST, "Steps must be a list.");
    }
    if (steps instanceof List<?> list) {
      var index = 1;
      for (var step : list) {
        var stepMap = map(step, "Step " + index);
        required(stepMap, "title", "Step " + index + " title");
        required(stepMap, "body", "Step " + index + " description");
        var shot = map(stepMap.get("shot"), "Step " + index + " image");
        required(shot, "src", "Step " + index + " image link");
        index++;
      }
    } else {
      document.put("steps", List.of());
    }
    if (!(document.get("facts") instanceof List<?>)) {
      document.put("facts", List.of());
    }
    var published = !Boolean.FALSE.equals(document.get("published"));
    document.put("slug", slug);
    document.put("kind", kind);
    document.put("name", name);
    document.put("published", published);
    if (!document.containsKey("kindLabel") || text(document.get("kindLabel"), "").isEmpty()) {
      document.put(
          "kindLabel",
          kind.equals("product") ? "CyberForgeTech product" : "Built for another business");
    }

    var existing = projects.findById(currentSlug).orElse(null);
    var sortOrder = existing == null ? projects.findAll().size() : existing.sortOrder();
    if (document.get("sortOrder") instanceof Number number) {
      sortOrder = number.intValue();
    }
    if (!slug.equals(currentSlug)) {
      if (projects.existsById(slug)) {
        throw new ApiException(HttpStatus.CONFLICT, "A project with that address already exists.");
      }
      if (existing != null) {
        projects.delete(existing);
        projects.flush();
        existing = null;
      }
    }
    var project = existing == null ? new PortfolioProject() : existing;
    project.update(slug, kind, name, published, sortOrder, document);
    projects.save(project);
    return document;
  }

  @Transactional
  void delete(String rawToken, String pathSlug) {
    requireEditor(rawToken);
    var slug = normalizeSlug(pathSlug);
    var existing = projects.findById(slug).orElseThrow(
        () -> new ApiException(HttpStatus.NOT_FOUND, "That saved project was not found."));
    projects.delete(existing);
  }

  private void requireEditor(String rawToken) {
    var session = auth.resolve(rawToken).orElseThrow(
        () -> new ApiException(HttpStatus.UNAUTHORIZED, "Sign in to edit projects."));
    var email = session.email().toLowerCase(Locale.ROOT);
    for (var allowed : editors.split(",")) {
      if (allowed.trim().toLowerCase(Locale.ROOT).equals(email)) {
        return;
      }
    }
    throw new ApiException(
        HttpStatus.FORBIDDEN,
        "This login cannot edit public projects. Sign in with the company email.");
  }

  private static String normalizeSlug(String raw) {
    var slug = raw == null ? "" : raw.trim().toLowerCase(Locale.ROOT);
    if (slug.length() < 2 || slug.length() > 60 || !slug.matches(SLUG)) {
      throw new ApiException(
          HttpStatus.BAD_REQUEST,
          "Use a short address made of lowercase letters, numbers and hyphens.");
    }
    return slug;
  }

  private static String required(Map<String, Object> body, String key, String label) {
    var value = text(body.get(key), "");
    if (value.isEmpty()) {
      throw new ApiException(HttpStatus.BAD_REQUEST, label + " is required.");
    }
    body.put(key, value);
    return value;
  }

  private static String text(Object value, String fallback) {
    if (value == null) {
      return fallback == null ? "" : fallback.trim();
    }
    var text = String.valueOf(value).trim();
    return text.isEmpty() ? (fallback == null ? "" : fallback.trim()) : text;
  }

  @SuppressWarnings("unchecked")
  private static Map<String, Object> map(Object value, String label) {
    if (value instanceof Map<?, ?> raw) {
      return (Map<String, Object>) raw;
    }
    throw new ApiException(HttpStatus.BAD_REQUEST, label + " is required.");
  }
}
