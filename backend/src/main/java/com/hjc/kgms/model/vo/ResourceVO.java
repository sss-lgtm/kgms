package com.hjc.kgms.model.vo;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class ResourceVO {
    private Long id;
    private String title;
    private String originalFilename;
    private String fileUrl;
    private Long fileSize;
    private String fileType;
    private String mimeType;
    private String description;
    private Long uploaderId;
    private String uploaderName;
    private String visibility;
    private LocalDate activityDate;
    private String extractedMetadata;
    private LocalDateTime createdAt;
    private List<SimpleOptionVO> classes;
    private List<SimpleOptionVO> themes;
    private List<SimpleOptionVO> tags;
    private Boolean favorite;
}
