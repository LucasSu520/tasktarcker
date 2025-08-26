package com.workhour.service;

import com.workhour.model.WorkSession;
import com.workhour.model.WorkStatus;
import com.workhour.model.WorkPeriod;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Service
public class WorkSessionService {
    
    @Autowired
    private DataStorageService dataStorageService;
    
    @Autowired
    private TaskService taskService;
    
    public WorkSession getWorkSession(LocalDate date) {
        return dataStorageService.getOrCreateWorkSession(date);
    }
    
    public WorkSession startWork(LocalDate date) throws IOException {
        WorkSession workSession = dataStorageService.getOrCreateWorkSession(date);
        
        if (workSession.getWorkStatus() == WorkStatus.OFF_WORK) {
            workSession.setWorkStatus(WorkStatus.ON_WORK);
            workSession.setWorkStartTime(LocalDateTime.now());
            workSession.setLastUpdateTime(LocalDateTime.now());
            
            dataStorageService.saveWorkSession(workSession);
        }
        
        return workSession;
    }
    
    public WorkSession endWork(LocalDate date) throws IOException {
        WorkSession workSession = dataStorageService.getOrCreateWorkSession(date);
        
        if (workSession.getWorkStatus() == WorkStatus.ON_WORK) {
            // 停止所有任务
            taskService.stopAllTasks(date);
            
            // 更新工作状态
            workSession.setWorkStatus(WorkStatus.OFF_WORK);
            workSession.setWorkEndTime(LocalDateTime.now());
            
            // 计算总工作时间
            if (workSession.getWorkStartTime() != null) {
                long workDuration = ChronoUnit.SECONDS.between(
                    workSession.getWorkStartTime(), 
                    workSession.getWorkEndTime()
                );
                workSession.setTotalWorkDuration(workSession.getTotalWorkDuration() + workDuration);
            }
            
            workSession.setLastUpdateTime(LocalDateTime.now());
            dataStorageService.saveWorkSession(workSession);
        }
        
        return workSession;
    }
    
    public WorkSession updateWorkDuration(LocalDate date) throws IOException {
        WorkSession workSession = dataStorageService.getOrCreateWorkSession(date);
        
        if (workSession.getWorkStatus() == WorkStatus.ON_WORK && workSession.getWorkStartTime() != null) {
            // 这里不更新totalWorkDuration，只在下班时更新
            workSession.setLastUpdateTime(LocalDateTime.now());
            dataStorageService.saveWorkSession(workSession);
        }
        
        return workSession;
    }
    
    public WorkSession updateWorkStartTime(LocalDate date, String startTime) throws IOException {
        WorkSession workSession = dataStorageService.getOrCreateWorkSession(date);
        
        // 解析时间字符串 (HH:mm:ss) 并设置到当前日期
        String[] timeParts = startTime.split(":");
        int hour = Integer.parseInt(timeParts[0]);
        int minute = Integer.parseInt(timeParts[1]);
        int second = Integer.parseInt(timeParts[2]);
        
        LocalDateTime newStartTime = date.atTime(hour, minute, second);
        workSession.setWorkStartTime(newStartTime);
        workSession.setLastUpdateTime(LocalDateTime.now());
        
        dataStorageService.saveWorkSession(workSession);
        return workSession;
    }
    
    public WorkSession updateTotalWorkDuration(LocalDate date, int totalDuration) throws IOException {
        WorkSession workSession = dataStorageService.getOrCreateWorkSession(date);
        
        workSession.setTotalWorkDuration(totalDuration);
        workSession.setLastUpdateTime(LocalDateTime.now());
        
        dataStorageService.saveWorkSession(workSession);
        return workSession;
    }
    
    public WorkSession addWorkPeriod(LocalDate date, String startTime, String endTime) throws IOException {
        WorkSession workSession = dataStorageService.getOrCreateWorkSession(date);
        WorkPeriod period = new WorkPeriod();
        period.setId(UUID.randomUUID().toString());
        period.setStartTime(LocalDateTime.parse(startTime.replace(" ", "T")));
        if (endTime != null && !endTime.isEmpty()) {
            period.setEndTime(LocalDateTime.parse(endTime.replace(" ", "T")));
        }
        workSession.getWorkPeriods().add(period);
        workSession.setLastUpdateTime(LocalDateTime.now());
        dataStorageService.saveWorkSession(workSession);
        return workSession;
    }
    
    public WorkSession updateWorkPeriod(LocalDate date, String periodId, String startTime, String endTime) throws IOException {
        WorkSession workSession = dataStorageService.getOrCreateWorkSession(date);
        WorkPeriod period = workSession.getWorkPeriods().stream()
                .filter(p -> p.getId().equals(periodId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("工作时段不存在"));
        
        period.setStartTime(LocalDateTime.parse(startTime.replace(" ", "T")));
        if (endTime != null && !endTime.isEmpty()) {
            period.setEndTime(LocalDateTime.parse(endTime.replace(" ", "T")));
        }
        workSession.setLastUpdateTime(LocalDateTime.now());
        dataStorageService.saveWorkSession(workSession);
        return workSession;
    }
    
    public WorkSession deleteWorkPeriod(LocalDate date, String periodId) throws IOException {
        WorkSession workSession = dataStorageService.getOrCreateWorkSession(date);
        workSession.getWorkPeriods().removeIf(p -> p.getId().equals(periodId));
        workSession.setLastUpdateTime(LocalDateTime.now());
        dataStorageService.saveWorkSession(workSession);
        return workSession;
    }
}
