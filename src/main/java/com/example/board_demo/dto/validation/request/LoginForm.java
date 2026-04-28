package com.example.board_demo.dto.validation.request;

import jakarta.validation.constraints.NotBlank;

public class LoginForm {
    @NotBlank(message = "账号不能为空")
    private String account;  // 从id改为account

    @NotBlank(message = "密码不能为空")
    private String password;


    // getters和setters
    public String getAccount() {
        return account;
    }

    public void setAccount(String account) {
        this.account = account;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}