package com.devops.profile.model;

public final class Profile {
    private final long id;
    private final String fullName;
    private final String roleTitle;
    private final String stackSummary;

    public Profile(long id, String fullName, String roleTitle, String stackSummary) {
        this.id = id;
        this.fullName = fullName;
        this.roleTitle = roleTitle;
        this.stackSummary = stackSummary;
    }

    public long getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public String getRoleTitle() {
        return roleTitle;
    }

    public String getStackSummary() {
        return stackSummary;
    }
}
