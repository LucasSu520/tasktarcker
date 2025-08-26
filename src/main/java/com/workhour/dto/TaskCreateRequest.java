package com.workhour.dto;

import javax.validation.constraints.NotBlank;

public class TaskCreateRequest {
    @NotBlank(message = "任务名称不能为空")
    private String name;
    
    private String description;
    
    public TaskCreateRequest() {}
    
    public TaskCreateRequest(String name, String description) {
        this.name = name;
        this.description = description;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
}