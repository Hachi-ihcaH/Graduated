package com.graduation.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

public class StudentCreateRequest {

    @NotBlank(message = "学号/账号不能为空")
    @Size(max = 64)
    private String username;

    @NotBlank(message = "初始密码不能为空")
    @Size(min = 6, max = 32)
    private String password;

    @Size(max = 64)
    private String realName;

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getRealName() {
        return realName;
    }

    public void setRealName(String realName) {
        this.realName = realName;
    }
}
