package com.cyberforgetech.identity;

import java.time.Instant;
import java.util.UUID;

public record SessionInfo(UUID sessionId, String email, Instant expiresAt, String rawToken) {}
