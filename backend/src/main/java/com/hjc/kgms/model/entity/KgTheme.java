package com.hjc.kgms.model.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class KgTheme {
    private Long id;
    private String themeName;
    private String description;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
