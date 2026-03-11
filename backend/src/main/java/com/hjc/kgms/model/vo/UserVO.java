package com.hjc.kgms.model.vo;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class UserVO {
    private Long id;
    private String username;
    private String realName;
    private Long classId;
    private String className;
    private Integer enabled;
    private List<String> roles;
    private String rolesCsv;
    private LocalDateTime createdAt;
}
