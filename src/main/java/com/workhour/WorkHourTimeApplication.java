package com.workhour;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class WorkHourTimeApplication {
    public static void main(String[] args) {
        SpringApplication.run(WorkHourTimeApplication.class, args);
    }
}