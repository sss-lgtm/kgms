package com.hjc.kgms.model.dto;

import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.NotBlank;
import java.time.LocalDate;
import java.util.List;

@Data
public class ResourceUpdateDTO {
    @NotBlank(message = "标题不能为空")
    private String title;
    private String description;
    private String visibility;

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate activityDate;

    private List<Long> classIds;
    private List<Long> themeIds;
    private List<Long> tagIds;
}
