package dev.chan.drive.app.storage;

import java.net.URL;
import java.time.Instant;
import java.util.Map;

public record PresignedUpload(URL url, Map<String, String> requiredHeaders, Instant expiresAt) {}
