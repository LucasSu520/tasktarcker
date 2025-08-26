package com.workhour.model;

public enum TaskStatus {
    STOPPED("已停止"),
    RUNNING("运行中");
    
    private final String description;
    
    TaskStatus(String description) {
        this.description = description;
    }
    
    public String getDescription() {
        return description;
    }
}