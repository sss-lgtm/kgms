package com.hjc.kgms.model.vo;

import lombok.Data;

import java.util.List;

@Data
public class CurrentUserVO {
    private Long id;
    private String username;
    private String realName;
    private Long classId;
    private List<String> roles;
}
