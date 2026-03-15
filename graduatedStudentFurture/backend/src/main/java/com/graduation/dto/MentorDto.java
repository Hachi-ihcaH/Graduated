package com.graduation.dto;

/**
 * 导师公开信息：仅含页面展示用字段，不含登录账号。
 */
public class MentorDto {
    private String displayName; // 页面展示名称（与登录账号独立）
    private String avatar;
    private String intro;
    private String researchDirection; // 研究方向，逗号分隔

    public String getDisplayName() { return displayName; }
    public void setDisplayName(String displayName) { this.displayName = displayName; }
    public String getAvatar() { return avatar; }
    public void setAvatar(String avatar) { this.avatar = avatar; }
    public String getIntro() { return intro; }
    public void setIntro(String intro) { this.intro = intro; }
    public String getResearchDirection() { return researchDirection; }
    public void setResearchDirection(String researchDirection) { this.researchDirection = researchDirection; }
}
