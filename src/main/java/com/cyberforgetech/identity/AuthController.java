package com.cyberforgetech.identity;

import java.time.Duration;
import java.util.Map;

import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
class AuthController {
  static final String COOKIE = AuthCookies.SESSION;

  private final PortalAuth auth;

  AuthController(PortalAuth auth) {
    this.auth = auth;
  }

  @PostMapping("/login")
  ResponseEntity<Map<String, Object>> login(@RequestBody Map<String, String> body) {
    var session = auth.login(body.get("email"), body.get("password"));
    return ResponseEntity.ok()
        .header(HttpHeaders.SET_COOKIE, sessionCookie(session.rawToken(), Duration.ofDays(1)).toString())
        .body(Map.of("ok", true, "email", session.email()));
  }

  @PostMapping("/logout")
  ResponseEntity<Map<String, Object>> logout(@CookieValue(name = COOKIE, required = false) String token) {
    auth.logout(token);
    return ResponseEntity.ok()
        .header(HttpHeaders.SET_COOKIE, sessionCookie("", Duration.ZERO).toString())
        .body(Map.of("ok", true));
  }

  @GetMapping("/me")
  ResponseEntity<Map<String, Object>> me(@CookieValue(name = COOKIE, required = false) String token) {
    return auth.resolve(token)
        .map(
            session ->
                ResponseEntity.ok(
                    Map.<String, Object>of("ok", true, "email", session.email())))
        .orElseGet(() -> ResponseEntity.status(401).body(Map.of("error", "Sign in to open the workspace.")));
  }

  private static ResponseCookie sessionCookie(String value, Duration maxAge) {
    return ResponseCookie.from(COOKIE, value)
        .httpOnly(true)
        .path("/")
        .sameSite("Lax")
        .maxAge(maxAge)
        .build();
  }
}
