package com.graduation.entity;

import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

@Entity
@Table(name = "sys_user")
public class SysUser {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Size(min = 1, max = 64)
    @Column(nullable = false, unique = true, length = 64)
    private String username;

    @NotBlank
    @Column(nullable = false, length = 128)
    private String password;

    @NotBlank
    @Column(nullable = false, length = 32)
    private String role; // ROLE_STUDENT / ROLE_ADMIN

    @Lob
    @Column(length = 65535)
    private String avatar; // Base64 WebP, 限 50KB

    @Column(length = 512)
    private String intro; // 个人简介，导师显示在首页

    @Column(name = "display_name", length = 64)
    private String displayName;

    @Column(name = "research_direction", length = 512)
    private String researchDirection; // 研究方向，逗号分隔标签

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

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

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getAvatar() {
        return avatar;
    }

    public void setAvatar(String avatar) {
        this.avatar = avatar;
    }

    public String getIntro() {
        return intro;
    }

    public void setIntro(String intro) {
        this.intro = intro;
    }

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public String getResearchDirection() {
        return researchDirection;
    }

    public void setResearchDirection(String researchDirection) {
        this.researchDirection = researchDirection;
    }
}
