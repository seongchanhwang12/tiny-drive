package dev.chan.drive.app.auth.domain;

public record AccessToken(String value, String type, long expiresIn) {}
