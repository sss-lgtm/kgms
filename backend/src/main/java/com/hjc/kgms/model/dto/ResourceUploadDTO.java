package com.hjc.kgms.model.dto;

import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Data
public class ResourceUploadDTO {
    private String title;
    private String description;
    private String visibility;

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate activityDate;

    // comma-separated id list, e.g. 1,2,3
    private String classIds;
    private String themeIds;
    private String tagIds;
}
