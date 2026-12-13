package com.cyberforgetech.workspace;

import java.util.Map;

import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.cyberforgetech.identity.AuthCookies;

@RestController
@RequestMapping("/api/workspace")
class WorkspaceController {
  private final WorkspaceService workspace;

  WorkspaceController(WorkspaceService workspace) {
    this.workspace = workspace;
  }

  @GetMapping
  WorkspaceService.WorkspaceView get(
      @CookieValue(name = AuthCookies.SESSION, required = false) String token) {
    return workspace.load(token);
  }

  @PostMapping("/tickets")
  WorkspaceService.TicketView ticket(
      @CookieValue(name = AuthCookies.SESSION, required = false) String token,
      @RequestBody Map<String, String> body) {
    return workspace.addTicket(token, body.get("title"));
  }

  @PostMapping("/vault")
  WorkspaceService.SecretView vault(
      @CookieValue(name = AuthCookies.SESSION, required = false) String token,
      @RequestBody Map<String, String> body) {
    return workspace.addSecret(token, body.get("name"), body.get("value"));
  }

  @PostMapping("/progress")
  WorkspaceService.MilestoneView progress(
      @CookieValue(name = AuthCookies.SESSION, required = false) String token,
      @RequestBody Map<String, Object> body) {
    var name = String.valueOf(body.getOrDefault("name", ""));
    var progress = body.get("progress") instanceof Number n ? n.intValue() : -1;
    var note = body.get("note") == null ? "" : String.valueOf(body.get("note"));
    return workspace.updateProgress(token, name, progress, note);
  }
}
