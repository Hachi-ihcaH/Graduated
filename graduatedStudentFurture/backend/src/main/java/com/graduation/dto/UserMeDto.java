package com.graduation.dto;

public class UserMeDto {
    private Long id;
    private String username;   // 登录账号（仅用于展示，不可通过本接口修改）
    private String displayName; // 页面展示名称（导师可改，与登录账号独立）
    private String role;
    private String avatar;
    private String intro;
    private String researchDirection; // 导师研究方向标签
    private StudentProfileDto profile;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getDisplayName() { return displayName; }
    public void setDisplayName(String displayName) { this.displayName = displayName; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public String getAvatar() { return avatar; }
    public void setAvatar(String avatar) { this.avatar = avatar; }
    public String getIntro() { return intro; }
    public void setIntro(String intro) { this.intro = intro; }
    public String getResearchDirection() { return researchDirection; }
    public void setResearchDirection(String researchDirection) { this.researchDirection = researchDirection; }
    public StudentProfileDto getProfile() { return profile; }
    public void setProfile(StudentProfileDto profile) { this.profile = profile; }
}
