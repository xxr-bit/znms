package com.zhimian.user.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RecruiterRegisterRequest {

    @NotBlank
    @Pattern(regexp = "^[A-Za-z0-9_]{4,20}$", message = "需 4-20 位字母、数字或下划线")
    private String username;

    @NotBlank
    @Email(message = "邮箱格式不正确")
    @Size(max = 120)
    private String email;

    @NotBlank
    @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d)[\\x21-\\x7E]{8,32}$",
            message = "需 8-32 位，且同时包含字母和数字")
    private String password;

    @NotBlank(message = "不能为空")
    @Size(max = 50)
    private String realName;

    @Size(max = 20)
    private String phone;

    @NotBlank(message = "不能为空")
    @Size(max = 100)
    private String companyName;

    @Size(max = 50)
    private String industry;

    @Size(max = 50)
    private String city;

    @Size(max = 1000)
    private String companyDescription;
}