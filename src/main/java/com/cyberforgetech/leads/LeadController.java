package com.cyberforgetech.leads;

import java.util.Map;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
class LeadController {
  private final LeadService leads;

  LeadController(LeadService leads) {
    this.leads = leads;
  }

  @PostMapping("/leads")
  ResponseEntity<Map<String, Object>> capture(@RequestBody Map<String, Object> body) {
    var id =
        leads.capture(
            new LeadService.LeadCaptureRequest(
                string(body, "kind"),
                string(body, "email"),
                string(body, "name"),
                string(body, "company"),
                string(body, "industry"),
                string(body, "bottleneck"),
                string(body, "notes"),
                string(body, "slot"),
                map(body.get("estimate"))));
    return ResponseEntity.ok(Map.of("ok", true, "id", id.toString()));
  }

  @PostMapping("/estimator")
  ResponseEntity<Map<String, Object>> estimator(@RequestBody Map<String, Object> body) {
    var product = string(body, "product");
    var scale = string(body, "scale");
    var hours = body.get("hoursPerWeek");
    var notes = (product == null ? "" : product) + " · " + (scale == null ? "" : scale) + " · " + hours + "h/week";
    var id =
        leads.capture(
            new LeadService.LeadCaptureRequest(
                "estimator",
                string(body, "email"),
                string(body, "name"),
                string(body, "company"),
                string(body, "industry"),
                string(body, "bottleneck"),
                notes,
                null,
                map(body.get("estimate"))));
    return ResponseEntity.ok(Map.of("ok", true, "id", id.toString()));
  }

  private static String string(Map<String, Object> body, String key) {
    var value = body.get(key);
    return value == null ? null : String.valueOf(value);
  }

  @SuppressWarnings("unchecked")
  private static Map<String, Object> map(Object value) {
    if (value instanceof Map<?, ?> raw) {
      return (Map<String, Object>) raw;
    }
    return null;
  }
}
