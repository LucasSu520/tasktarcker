package com.workhour.model;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class WorkSession {
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate date;
    
    private WorkStatus workStatus;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime workStartTime;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime workEndTime;
    
    // 总工作时间（秒）
    private long totalWorkDuration;
    
    // 工作时段列表
    private List<WorkPeriod> workPeriods;
    
    private List<Task> tasks;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime lastUpdateTime;
    
    public WorkSession() {
        this.date = LocalDate.now();
        this.workStatus = WorkStatus.OFF_WORK;
        this.totalWorkDuration = 0L;
        this.workPeriods = new ArrayList<>();
        this.tasks = new ArrayList<>();
        this.lastUpdateTime = LocalDateTime.now();
    }
    
    public WorkSession(LocalDate date) {
        this();
        this.date = date;
    }
    
    // Getters and Setters
    public LocalDate getDate() {
        return date;
    }
    
    public void setDate(LocalDate date) {
        this.date = date;
    }
    
    public WorkStatus getWorkStatus() {
        return workStatus;
    }
    
    public void setWorkStatus(WorkStatus workStatus) {
        this.workStatus = workStatus;
    }
    
    public LocalDateTime getWorkStartTime() {
        return workStartTime;
    }
    
    public void setWorkStartTime(LocalDateTime workStartTime) {
        this.workStartTime = workStartTime;
    }
    
    public LocalDateTime getWorkEndTime() {
        return workEndTime;
    }
    
    public void setWorkEndTime(LocalDateTime workEndTime) {
        this.workEndTime = workEndTime;
    }
    
    public long getTotalWorkDuration() {
        return totalWorkDuration;
    }
    
    public void setTotalWorkDuration(long totalWorkDuration) {
        this.totalWorkDuration = totalWorkDuration;
    }
    
    public List<WorkPeriod> getWorkPeriods() {
        return workPeriods;
    }

    public void setWorkPeriods(List<WorkPeriod> workPeriods) {
        this.workPeriods = workPeriods;
    }

    public List<Task> getTasks() {
        return tasks;
    }

    public void setTasks(List<Task> tasks) {
        this.tasks = tasks;
    }
    
    public LocalDateTime getLastUpdateTime() {
        return lastUpdateTime;
    }
    
    public void setLastUpdateTime(LocalDateTime lastUpdateTime) {
        this.lastUpdateTime = lastUpdateTime;
    }
}