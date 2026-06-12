package com.devops.profile.model;

public final class DatabaseResult {
    private final boolean up;
    private final String message;
    private final Profile profile;

    private DatabaseResult(boolean up, String message, Profile profile) {
        this.up = up;
        this.message = message;
        this.profile = profile;
    }

    public static DatabaseResult up(String message, Profile profile) {
        return new DatabaseResult(true, message, profile);
    }

    public static DatabaseResult down(String message) {
        return new DatabaseResult(false, message, null);
    }

    public boolean isUp() {
        return up;
    }

    public String getMessage() {
        return message;
    }

    public Profile getProfile() {
        return profile;
    }
}
