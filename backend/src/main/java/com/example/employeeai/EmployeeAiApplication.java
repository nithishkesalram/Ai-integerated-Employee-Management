package com.example.employeeai;

import com.example.employeeai.config.DotenvLoader;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class EmployeeAiApplication {

    public static void main(String[] args) {
        DotenvLoader.load();
        SpringApplication.run(EmployeeAiApplication.class, args);
    }
}
