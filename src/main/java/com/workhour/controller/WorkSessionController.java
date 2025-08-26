package com.workhour.controller;

import com.workhour.dto.ApiResponse;
import com.workhour.model.WorkSession;
import com.workhour.service.WorkSessionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.time.LocalDate;

@RestController
@RequestMapping("/work-session")
@CrossOrigin(origins = "*")
public class WorkSessionController {
    
    @Autowired
    private WorkSessionService workSessionService;
    
    @GetMapping
    public ResponseEntity<ApiResponse<WorkSession>> getWorkSession(
            @RequestParam(defaultValue = "#{T(java.time.LocalDate).now()}") 
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        
        WorkSession workSession = workSessionService.getWorkSession(date);
        return ResponseEntity.ok(ApiResponse.success(workSession));
    }
    
    @PostMapping("/start")
    public ResponseEntity<ApiResponse<WorkSession>> startWork(
            @RequestParam(defaultValue = "#{T(java.time.LocalDate).now()}") 
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        
        try {
            WorkSession workSession = workSessionService.startWork(date);
            return ResponseEntity.ok(ApiResponse.success(workSession, "上班打卡成功"));
        } catch (IOException e) {
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error("上班打卡失败: " + e.getMessage()));
        }
    }
    
    @PostMapping("/end")
    public ResponseEntity<ApiResponse<WorkSession>> endWork(
            @RequestParam(defaultValue = "#{T(java.time.LocalDate).now()}") 
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        
        try {
            WorkSession workSession = workSessionService.endWork(date);
            return ResponseEntity.ok(ApiResponse.success(workSession, "下班打卡成功"));
        } catch (IOException e) {
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error("下班打卡失败: " + e.getMessage()));
        }
    }
    
    @PostMapping("/update-duration")
    public ResponseEntity<ApiResponse<WorkSession>> updateWorkDuration(
            @RequestParam(defaultValue = "#{T(java.time.LocalDate).now()}") 
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        
        try {
            WorkSession workSession = workSessionService.updateWorkDuration(date);
            return ResponseEntity.ok(ApiResponse.success(workSession));
        } catch (IOException e) {
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error("更新工作时长失败: " + e.getMessage()));
        }
    }
    
    @PutMapping("/start-time")
    public ResponseEntity<ApiResponse<WorkSession>> updateWorkStartTime(
            @RequestBody UpdateStartTimeRequest request,
            @RequestParam(defaultValue = "#{T(java.time.LocalDate).now()}") 
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        
        try {
            WorkSession workSession = workSessionService.updateWorkStartTime(date, request.getStartTime());
            return ResponseEntity.ok(ApiResponse.success(workSession, "上班时间修改成功"));
        } catch (IOException e) {
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error("修改上班时间失败: " + e.getMessage()));
        }
    }
    
    @PutMapping("/total-duration")
    public ResponseEntity<ApiResponse<WorkSession>> updateTotalWorkDuration(
            @RequestBody UpdateTotalDurationRequest request,
            @RequestParam(defaultValue = "#{T(java.time.LocalDate).now()}") 
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        
        try {
            WorkSession workSession = workSessionService.updateTotalWorkDuration(date, request.getTotalDuration());
            return ResponseEntity.ok(ApiResponse.success(workSession, "总工作时间修改成功"));
        } catch (IOException e) {
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error("修改总工作时间失败: " + e.getMessage()));
        }
    }
    
    // 内部类用于请求体
    public static class UpdateStartTimeRequest {
        private String startTime;
        
        public String getStartTime() {
            return startTime;
        }
        
        public void setStartTime(String startTime) {
            this.startTime = startTime;
        }
    }
    
    public static class UpdateTotalDurationRequest {
        private int totalDuration;
        
        public int getTotalDuration() {
            return totalDuration;
        }
        
        public void setTotalDuration(int totalDuration) {
            this.totalDuration = totalDuration;
        }
    }
    
    @PostMapping("/work-periods")
    public ResponseEntity<ApiResponse<WorkSession>> addWorkPeriod(
            @RequestBody AddWorkPeriodRequest request,
            @RequestParam(defaultValue = "#{T(java.time.LocalDate).now()}")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        
        try {
            WorkSession workSession = workSessionService.addWorkPeriod(date, request.getStartTime(), request.getEndTime());
            return ResponseEntity.ok(ApiResponse.success(workSession, "工作时段添加成功"));
        } catch (IOException e) {
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error("添加工作时段失败: " + e.getMessage()));
        }
    }

    @PutMapping("/work-periods/{periodId}")
    public ResponseEntity<ApiResponse<WorkSession>> updateWorkPeriod(
            @PathVariable String periodId,
            @RequestBody UpdateWorkPeriodRequest request,
            @RequestParam(defaultValue = "#{T(java.time.LocalDate).now()}")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        
        try {
            WorkSession workSession = workSessionService.updateWorkPeriod(date, periodId, request.getStartTime(), request.getEndTime());
            return ResponseEntity.ok(ApiResponse.success(workSession, "工作时段修改成功"));
        } catch (IOException e) {
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error("修改工作时段失败: " + e.getMessage()));
        }
    }

    @DeleteMapping("/work-periods/{periodId}")
    public ResponseEntity<ApiResponse<WorkSession>> deleteWorkPeriod(
            @PathVariable String periodId,
            @RequestParam(defaultValue = "#{T(java.time.LocalDate).now()}")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        
        try {
            WorkSession workSession = workSessionService.deleteWorkPeriod(date, periodId);
            return ResponseEntity.ok(ApiResponse.success(workSession, "工作时段删除成功"));
        } catch (IOException e) {
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error("删除工作时段失败: " + e.getMessage()));
        }
    }
    
    public static class AddWorkPeriodRequest {
        private String startTime;
        private String endTime;
        
        public String getStartTime() {
            return startTime;
        }
        
        public void setStartTime(String startTime) {
            this.startTime = startTime;
        }
        
        public String getEndTime() {
            return endTime;
        }
        
        public void setEndTime(String endTime) {
            this.endTime = endTime;
        }
    }
    
    public static class UpdateWorkPeriodRequest {
        private String startTime;
        private String endTime;
        
        public String getStartTime() {
            return startTime;
        }
        
        public void setStartTime(String startTime) {
            this.startTime = startTime;
        }
        
        public String getEndTime() {
            return endTime;
        }
        
        public void setEndTime(String endTime) {
            this.endTime = endTime;
        }
    }
}
