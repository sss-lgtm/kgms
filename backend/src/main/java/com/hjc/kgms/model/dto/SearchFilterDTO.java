package com.hjc.kgms.model.dto;

import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.util.List;

@Data
public class SearchFilterDTO {
    private String keyword;
    private List<Long> classIds;
    private List<Long> themeIds;
    private Long uploaderId;
    private List<String> fileTypes;
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate startDate;
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate endDate;
    private Integer pageNo = 1;
    private Integer pageSize = 10;
    private String sortBy = "created_at";
    private String sortOrder = "desc";
}
