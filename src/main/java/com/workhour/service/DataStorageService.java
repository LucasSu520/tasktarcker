package com.workhour.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.workhour.model.WorkSession;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

@Service
public class DataStorageService {
    
    @Value("${app.data.storage-path:./data}")
    private String storagePath;
    
    private final ObjectMapper objectMapper;
    
    public DataStorageService() {
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
    }
    
    public void saveWorkSession(WorkSession workSession) throws IOException {
        String fileName = generateFileName(workSession.getDate());
        File file = new File(storagePath, fileName);
        
        // 确保目录存在
        file.getParentFile().mkdirs();
        
        objectMapper.writeValue(file, workSession);
    }
    
    public Optional<WorkSession> loadWorkSession(LocalDate date) {
        String fileName = generateFileName(date);
        File file = new File(storagePath, fileName);
        
        if (!file.exists()) {
            return Optional.empty();
        }
        
        try {
            WorkSession workSession = objectMapper.readValue(file, WorkSession.class);
            return Optional.of(workSession);
        } catch (IOException e) {
            return Optional.empty();
        }
    }
    
    public WorkSession getOrCreateWorkSession(LocalDate date) {
        return loadWorkSession(date).orElse(new WorkSession(date));
    }
    
    private String generateFileName(LocalDate date) {
        return date.format(DateTimeFormatter.ofPattern("yyyy-MM")) + "-tasktime.json";
    }
}