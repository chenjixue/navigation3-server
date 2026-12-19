package com.example.navigation3.admin.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 用户登录参数
 * Created by macro on 2018/4/26.
 */
@Data
@EqualsAndHashCode
public class UmsAdminLoginParam {
    @NotEmpty
    @Schema(
            title = "用户名",
            requiredMode = Schema.RequiredMode.REQUIRED,
            defaultValue = "admin",
            example = "admin"
    )
    private String username;
    @NotEmpty
    @Schema(
            title = "密码",
            requiredMode = Schema.RequiredMode.REQUIRED,
            defaultValue = "macro123",
            example = "macro123"
    )
    private String password;
}
