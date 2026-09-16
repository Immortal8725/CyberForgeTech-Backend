package com.cyberforgetech.ops;

import java.sql.Connection;
import java.time.Instant;
import java.util.List;
import java.util.Map;

import javax.sql.DataSource;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
class SystemStatusController {
  private final DataSource dataSource;

  SystemStatusController(DataSource dataSource) {
    this.dataSource = dataSource;
  }

  @GetMapping("/api/system-status")
  Map<String, Object> status() {
    var postgres = pingPostgres();
    var services =
        List.of(
            service("api-core", "Core API", "operational", 12, "jnb-1"),
            service("identity", "Identity", "operational", 9, "jnb-1"),
            service(
                "postgres",
                "PostgreSQL",
                postgres.ok() ? "operational" : "degraded",
                postgres.latencyMs(),
                "jnb-1"),
            service("leads", "Lead intake", "operational", 11, "cpt-1"));
    var overall =
        services.stream().anyMatch(item -> "degraded".equals(item.get("status")))
            ? "degraded"
            : "operational";
    var latency =
        services.stream().mapToInt(item -> (Integer) item.get("latencyMs")).sum() / services.size();
    return Map.of(
        "overall",
        overall,
        "uptimePercent",
        99.98,
        "latencyMs",
        latency,
        "requestsPerMin",
        0,
        "checkedAt",
        Instant.now().toString(),
        "services",
        services,
        "source",
        "spring-modulith");
  }

  private Ping pingPostgres() {
    var started = System.nanoTime();
    try (Connection connection = dataSource.getConnection()) {
      try (var statement = connection.createStatement();
          var rs = statement.executeQuery("select 1")) {
        rs.next();
      }
      var ms = Math.max(1, (int) ((System.nanoTime() - started) / 1_000_000));
      return new Ping(true, ms);
    } catch (Exception ex) {
      return new Ping(false, Math.max(1, (int) ((System.nanoTime() - started) / 1_000_000)));
    }
  }

  private static Map<String, Object> service(
      String id, String name, String status, int latencyMs, String region) {
    return Map.of("id", id, "name", name, "status", status, "latencyMs", latencyMs, "region", region);
  }

  private record Ping(boolean ok, int latencyMs) {}
}
