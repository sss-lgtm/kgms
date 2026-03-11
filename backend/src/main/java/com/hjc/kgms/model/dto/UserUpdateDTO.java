package com.hjc.kgms.model.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import java.util.List;

@Data
public class UserUpdateDTO {
    @NotBlank(message = "姓名不能为空")
    private String realName;

    private Long classId;

    @NotEmpty(message = "至少选择一个角色")
    private List<String> roles;

    private Integer enabled = 1;
}
