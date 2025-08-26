package com.workhour.controller;

import com.workhour.dto.ApiResponse;
import com.workhour.dto.TaskCreateRequest;
import com.workhour.dto.TaskUpdateRequest;
import com.workhour.model.Task;
import com.workhour.service.TaskService;
import javax.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/tasks")
@CrossOrigin(origins = "*")
public class TaskController {
    
    @Autowired
    private TaskService taskService;
    
    @GetMapping
    public ResponseEntity<ApiResponse<List<Task>>> getAllTasks(
            @RequestParam(defaultValue = "#{T(java.time.LocalDate).now()}") 
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        
        List<Task> tasks = taskService.getAllTasks(date);
        return ResponseEntity.ok(ApiResponse.success(tasks));
    }
    
    @GetMapping("/{taskId}")
    public ResponseEntity<ApiResponse<Task>> getTask(
            @PathVariable String taskId,
            @RequestParam(defaultValue = "#{T(java.time.LocalDate).now()}") 
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        
        Optional<Task> task = taskService.getTaskById(taskId, date);
        if (task.isPresent()) {
            return ResponseEntity.ok(ApiResponse.success(task.get()));
        } else {
            return ResponseEntity.notFound().build();
        }
    }
    
    @PostMapping
    public ResponseEntity<ApiResponse<Task>> createTask(
            @Valid @RequestBody TaskCreateRequest request,
            @RequestParam(defaultValue = "#{T(java.time.LocalDate).now()}") 
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        
        try {
            Task task = taskService.createTask(request, date);
            return ResponseEntity.ok(ApiResponse.success(task, "任务创建成功"));
        } catch (IOException e) {
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error("任务创建失败: " + e.getMessage()));
        }
    }
    
    @PutMapping("/{taskId}")
    public ResponseEntity<ApiResponse<Task>> updateTask(
            @PathVariable String taskId,
            @Valid @RequestBody TaskUpdateRequest request,
            @RequestParam(defaultValue = "#{T(java.time.LocalDate).now()}") 
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        
        try {
            Optional<Task> task = taskService.updateTask(taskId, request, date);
            if (task.isPresent()) {
                return ResponseEntity.ok(ApiResponse.success(task.get(), "任务更新成功"));
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (IOException e) {
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error("任务更新失败: " + e.getMessage()));
        }
    }
    
    @DeleteMapping("/{taskId}")
    public ResponseEntity<ApiResponse<Void>> deleteTask(
            @PathVariable String taskId,
            @RequestParam(defaultValue = "#{T(java.time.LocalDate).now()}") 
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        
        try {
            boolean deleted = taskService.deleteTask(taskId, date);
            if (deleted) {
                return ResponseEntity.ok(ApiResponse.success(null, "任务删除成功"));
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (IOException e) {
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error("任务删除失败: " + e.getMessage()));
        }
    }
    
    @PostMapping("/{taskId}/start")
    public ResponseEntity<ApiResponse<Task>> startTask(
            @PathVariable String taskId,
            @RequestParam(defaultValue = "#{T(java.time.LocalDate).now()}") 
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        
        try {
            Optional<Task> task = taskService.startTask(taskId, date);
            if (task.isPresent()) {
                return ResponseEntity.ok(ApiResponse.success(task.get(), "任务开始成功"));
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        } catch (IOException e) {
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error("任务开始失败: " + e.getMessage()));
        }
    }
    
    @PostMapping("/{taskId}/stop")
    public ResponseEntity<ApiResponse<Task>> stopTask(
            @PathVariable String taskId,
            @RequestParam(defaultValue = "#{T(java.time.LocalDate).now()}") 
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        
        try {
            Optional<Task> task = taskService.stopTask(taskId, date);
            if (task.isPresent()) {
                return ResponseEntity.ok(ApiResponse.success(task.get(), "任务停止成功"));
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (IOException e) {
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error("任务停止失败: " + e.getMessage()));
        }
    }
    
    @PutMapping("/{taskId}/duration")
    public ResponseEntity<ApiResponse<Task>> updateTaskDuration(
            @PathVariable String taskId,
            @RequestBody UpdateTaskDurationRequest request,
            @RequestParam(defaultValue = "#{T(java.time.LocalDate).now()}") 
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        
        try {
            Optional<Task> task = taskService.updateTaskDuration(taskId, request.getTotalDuration(), date);
            if (task.isPresent()) {
                return ResponseEntity.ok(ApiResponse.success(task.get(), "任务时间修改成功"));
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (IOException e) {
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error("修改任务时间失败: " + e.getMessage()));
        }
    }
    
    // 内部类用于请求体
    public static class UpdateTaskDurationRequest {
        private int totalDuration;
        
        public int getTotalDuration() {
            return totalDuration;
        }
        
        public void setTotalDuration(int totalDuration) {
            this.totalDuration = totalDuration;
        }
    }
}