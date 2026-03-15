package com.graduation.dto;

public class StudentProfileDto {
    private Long id;
    private Long userId;
    private String realName;
    private String gender;
    private String avatar; // 列表展示用，来自 sys_user
    private Integer gradYear;
    private String degree;  // 学历：本科、硕士、博士
    private String company;
    private String companyType;
    private String contact;
    private String position;
    private String motto;   // 座右铭
    private String message; // 最想跟恒哥说的一句话
    private Boolean isVisible;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getRealName() { return realName; }
    public void setRealName(String realName) { this.realName = realName; }
    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }
    public Integer getGradYear() { return gradYear; }
    public void setGradYear(Integer gradYear) { this.gradYear = gradYear; }
    public String getDegree() { return degree; }
    public void setDegree(String degree) { this.degree = degree; }
    public String getCompany() { return company; }
    public void setCompany(String company) { this.company = company; }
    public String getCompanyType() { return companyType; }
    public void setCompanyType(String companyType) { this.companyType = companyType; }
    public String getAvatar() { return avatar; }
    public void setAvatar(String avatar) { this.avatar = avatar; }
    public String getContact() { return contact; }
    public void setContact(String contact) { this.contact = contact; }
    public String getPosition() { return position; }
    public void setPosition(String position) { this.position = position; }
    public String getMotto() { return motto; }
    public void setMotto(String motto) { this.motto = motto; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public Boolean getIsVisible() { return isVisible; }
    public void setIsVisible(Boolean visible) { isVisible = visible; }
}
