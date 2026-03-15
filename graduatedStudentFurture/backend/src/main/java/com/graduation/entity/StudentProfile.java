package com.graduation.entity;

import javax.persistence.*;
import javax.validation.constraints.NotNull;

@Entity
@Table(name = "student_profile")
public class StudentProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "real_name", length = 64)
    private String realName;

    @Column(length = 16)
    private String gender;

    @Column(name = "grad_year")
    private Integer gradYear;

    @Column(length = 32)
    private String degree; // 学历：本科、硕士、博士

    @Column(length = 256)
    private String company;

    @Column(name = "company_type", length = 64)
    private String companyType;

    @Column(length = 128)
    private String contact;

    @Column(length = 128)
    private String position;

    @Column(length = 256)
    private String motto; // 座右铭

    @Column(length = 2048)
    private String message; // 最想跟恒哥说的一句话


    @Column(name = "is_visible", nullable = false)
    private Boolean isVisible = true;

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
