package com.example.board_demo.dto.validation.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ProfileUpdateForm {
    @Size(min = 2, max = 20, message = "用户名长度2-20位")
    private String username;

    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;

    private String oldPassword;

    @Size(min = 6, max = 20, message = "密码长度6-20位")
    private String newPassword;

    private String confirmPassword;

    private String address;

}