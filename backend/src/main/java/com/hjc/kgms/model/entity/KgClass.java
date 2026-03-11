package com.hjc.kgms.model.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class KgClass {
    private Long id;
    private String className;
    private String grade;
    private String description;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
