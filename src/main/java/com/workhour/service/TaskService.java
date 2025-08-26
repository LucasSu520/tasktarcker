package com.workhour.service;

import com.workhour.dto.TaskCreateRequest;
import com.workhour.dto.TaskUpdateRequest;
import com.workhour.model.Task;
import com.workhour.model.TaskStatus;
import com.workhour.model.WorkSession;
import com.workhour.model.WorkStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class TaskService {
    
    @Autowired
    private DataStorageService dataStorageService;
    
    public List<Task> getAllTasks(LocalDate date) {
        WorkSession workSession = dataStorageService.getOrCreateWorkSession(date);
        return workSession.getTasks();
    }
    
    public Optional<Task> getTaskById(String taskId, LocalDate date) {
        return getAllTasks(date).stream()
                .filter(task -> task.getId().equals(taskId))
                .findFirst();
    }
    
    public Task createTask(TaskCreateRequest request, LocalDate date) throws IOException {
        WorkSession workSession = dataStorageService.getOrCreateWorkSession(date);
        
        String taskId = UUID.randomUUID().toString();
        Task task = new Task(taskId, request.getName(), request.getDescription());
        
        workSession.getTasks().add(task);
        workSession.setLastUpdateTime(LocalDateTime.now());
        
        dataStorageService.saveWorkSession(workSession);
        return task;
    }
    
    public Optional<Task> updateTask(String taskId, TaskUpdateRequest request, LocalDate date) throws IOException {
        WorkSession workSession = dataStorageService.getOrCreateWorkSession(date);
        
        Optional<Task> taskOpt = workSession.getTasks().stream()
                .filter(task -> task.getId().equals(taskId))
                .findFirst();
        
        if (taskOpt.isPresent()) {
            Task task = taskOpt.get();
            task.setName(request.getName());
            task.setDescription(request.getDescription());
            task.setUpdateTime(LocalDateTime.now());
            
            workSession.setLastUpdateTime(LocalDateTime.now());
            dataStorageService.saveWorkSession(workSession);
            return Optional.of(task);
        }
        
        return Optional.empty();
    }
    
    public boolean deleteTask(String taskId, LocalDate date) throws IOException {
        WorkSession workSession = dataStorageService.getOrCreateWorkSession(date);
        
        boolean removed = workSession.getTasks().removeIf(task -> task.getId().equals(taskId));
        
        if (removed) {
            workSession.setLastUpdateTime(LocalDateTime.now());
            dataStorageService.saveWorkSession(workSession);
        }
        
        return removed;
    }
    
    public Optional<Task> startTask(String taskId, LocalDate date) throws IOException {
        WorkSession workSession = dataStorageService.getOrCreateWorkSession(date);
        
        // 检查是否已上班
        if (workSession.getWorkStatus() != WorkStatus.ON_WORK) {
            throw new IllegalStateException("请先上班后再开始任务");
        }
        
        // 停止其他所有任务
        workSession.getTasks().forEach(task -> {
            if (task.getStatus() == TaskStatus.RUNNING) {
                stopTaskInternal(task);
            }
        });
        
        // 启动指定任务
        Optional<Task> taskOpt = workSession.getTasks().stream()
                .filter(task -> task.getId().equals(taskId))
                .findFirst();
        
        if (taskOpt.isPresent()) {
            Task task = taskOpt.get();
            task.setStatus(TaskStatus.RUNNING);
            task.setLastStartTime(LocalDateTime.now());
            task.setUpdateTime(LocalDateTime.now());
            
            workSession.setLastUpdateTime(LocalDateTime.now());
            dataStorageService.saveWorkSession(workSession);
            return Optional.of(task);
        }
        
        return Optional.empty();
    }
    
    public Optional<Task> stopTask(String taskId, LocalDate date) throws IOException {
        WorkSession workSession = dataStorageService.getOrCreateWorkSession(date);
        
        Optional<Task> taskOpt = workSession.getTasks().stream()
                .filter(task -> task.getId().equals(taskId))
                .findFirst();
        
        if (taskOpt.isPresent()) {
            Task task = taskOpt.get();
            stopTaskInternal(task);
            
            workSession.setLastUpdateTime(LocalDateTime.now());
            dataStorageService.saveWorkSession(workSession);
            return Optional.of(task);
        }
        
        return Optional.empty();
    }
    
    public void stopAllTasks(LocalDate date) throws IOException {
        WorkSession workSession = dataStorageService.getOrCreateWorkSession(date);
        
        workSession.getTasks().forEach(this::stopTaskInternal);
        workSession.setLastUpdateTime(LocalDateTime.now());
        
        dataStorageService.saveWorkSession(workSession);
    }
    
    public Optional<Task> updateTaskDuration(String taskId, int totalDuration, LocalDate date) throws IOException {
        WorkSession workSession = dataStorageService.getOrCreateWorkSession(date);
        
        Optional<Task> taskOpt = workSession.getTasks().stream()
                .filter(task -> task.getId().equals(taskId))
                .findFirst();
        
        if (taskOpt.isPresent()) {
            Task task = taskOpt.get();
            task.setTotalDuration(totalDuration);
            task.setUpdateTime(LocalDateTime.now());
            
            workSession.setLastUpdateTime(LocalDateTime.now());
            dataStorageService.saveWorkSession(workSession);
            return Optional.of(task);
        }
        
        return Optional.empty();
    }
    
    private void stopTaskInternal(Task task) {
        if (task.getStatus() == TaskStatus.RUNNING && task.getLastStartTime() != null) {
            long duration = ChronoUnit.SECONDS.between(task.getLastStartTime(), LocalDateTime.now());
            task.setTotalDuration(task.getTotalDuration() + duration);
            task.setStatus(TaskStatus.STOPPED);
            task.setLastStartTime(null);
            task.setUpdateTime(LocalDateTime.now());
        }
    }
}