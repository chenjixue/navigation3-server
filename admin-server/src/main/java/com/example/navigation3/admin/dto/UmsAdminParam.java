package com.example.navigation3.admin.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UmsAdminParam {
    public interface Registration extends jakarta.validation.groups.Default {}

    @NotBlank(groups = Registration.class)
    @Size(max = 64)
    private String username;
    @NotBlank(groups = Registration.class)
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String password;
    @Size(max = 500)
    private String icon;
    @Email
    @Size(max = 100)
    private String email;
    @Size(max = 200)
    private String nickName;
    @Size(max = 500)
    private String note;
    @Min(0)
    @Max(1)
    private Integer status;
}
