package com.dcdoctor.model;

public class ActivityLog {
    private int logId;
    private String logTime;
    private String username;
    private String role;
    private String action;
    private String description;

    public ActivityLog(int logId,
                       String logTime,
                       String username,
                       String role,
                       String action,
                       String description) {
        this.logId = logId;
        this.logTime = logTime;
        this.username = username;
        this.role = role;
        this.action = action;
        this.description = description;
    }

    public int getLogId() {
        return logId;
    }

    public String getLogTime() {
        return logTime;
    }

    public String getUsername() {
        return username;
    }

    public String getRole() {
        return role;
    }

    public String getAction() {
        return action;
    }

    public String getDescription() {
        return description;
    }
}