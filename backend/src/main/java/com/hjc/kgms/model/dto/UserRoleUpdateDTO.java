package com.hjc.kgms.model.dto;

import lombok.Data;

import javax.validation.constraints.NotEmpty;
import java.util.List;

@Data
public class UserRoleUpdateDTO {
    @NotEmpty(message = "至少选择一个角色")
    private List<String> roles;
}
