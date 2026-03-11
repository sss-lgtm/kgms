package com.hjc.kgms.model.entity;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class KgResource {
    private Long id;
    private String title;
    private String originalFilename;
    private String objectKey;
    private String storageProvider;
    private String fileUrl;
    private Long fileSize;
    private String fileType;
    private String mimeType;
    private String description;
    private Long uploaderId;
    private String visibility;
    private LocalDate activityDate;
    private String extractedMetadata;
    private String searchableText;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
