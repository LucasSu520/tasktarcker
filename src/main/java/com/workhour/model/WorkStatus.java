package com.workhour.model;

public enum WorkStatus {
    OFF_WORK("下班"),
    ON_WORK("上班");
    
    private final String description;
    
    WorkStatus(String description) {
        this.description = description;
    }
    
    public String getDescription() {
        return description;
    }
}