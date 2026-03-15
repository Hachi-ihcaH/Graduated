package com.graduation.service;

import com.graduation.dto.MentorDto;
import com.graduation.dto.StudentProfileDto;
import com.graduation.entity.StudentProfile;
import com.graduation.entity.SysUser;
import com.graduation.repository.StudentProfileRepository;
import com.graduation.repository.SysUserRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class PublicService {

    private static final String ROLE_ADMIN = "ROLE_ADMIN";

    private final StudentProfileRepository profileRepository;
    private final SysUserRepository userRepository;

    public PublicService(StudentProfileRepository profileRepository, SysUserRepository userRepository) {
        this.profileRepository = profileRepository;
        this.userRepository = userRepository;
    }

    /** 首页可见学生简要列表，支持按年份、去向性质筛选 */
    public List<StudentProfileDto> listVisible(Integer gradYear, String companyType) {
        List<StudentProfile> list = profileRepository.findByIsVisibleTrueOrderByGradYearAscRealNameAsc();
        return list.stream()
                .filter(d -> gradYear == null || (d.getGradYear() != null && d.getGradYear().equals(gradYear)))
                .filter(d -> companyType == null || companyType.trim().isEmpty()
                        || (d.getCompanyType() != null && d.getCompanyType().contains(companyType.trim())))
                .map(this::toBriefDto)
                .collect(Collectors.toList());
    }

    /** 学生详情（完整字段，用于弹窗） */
    public StudentProfileDto getDetail(Long id) {
        StudentProfile p = profileRepository.findById(id).orElse(null);
        return p != null ? toFullDto(p) : null;
    }

    /** 导师信息（头像、简介，用于首页 Hero）。固定取登录账号为 admin 的导师，与个人中心编辑的是同一用户。 */
    public MentorDto getMentor() {
        return userRepository.findByUsername("admin")
                .filter(u -> ROLE_ADMIN.equals(u.getRole()))
                .map(u -> {
                    MentorDto d = new MentorDto();
                    String showName = u.getDisplayName();
                    d.setDisplayName(showName != null && !showName.trim().isEmpty() ? showName.trim() : u.getUsername());
                    d.setAvatar(u.getAvatar());
                    d.setIntro(u.getIntro());
                    d.setResearchDirection(u.getResearchDirection());
                    return d;
                })
                .orElse(null);
    }

    private StudentProfileDto toBriefDto(StudentProfile p) {
        StudentProfileDto dto = new StudentProfileDto();
        dto.setId(p.getId());
        dto.setUserId(p.getUserId());
        dto.setRealName(p.getRealName());
        dto.setGender(p.getGender());
        dto.setGradYear(p.getGradYear());
        dto.setDegree(p.getDegree());
        dto.setCompany(p.getCompany());
        dto.setCompanyType(p.getCompanyType());
        dto.setPosition(p.getPosition());
        dto.setMotto(p.getMotto());
        userRepository.findById(p.getUserId()).ifPresent(u -> dto.setAvatar(u.getAvatar()));
        return dto;
    }

    private StudentProfileDto toFullDto(StudentProfile p) {
        StudentProfileDto dto = new StudentProfileDto();
        dto.setId(p.getId());
        dto.setUserId(p.getUserId());
        dto.setRealName(p.getRealName());
        dto.setGender(p.getGender());
        dto.setGradYear(p.getGradYear());
        dto.setDegree(p.getDegree());
        dto.setCompany(p.getCompany());
        dto.setCompanyType(p.getCompanyType());
        dto.setContact(p.getContact());
        dto.setPosition(p.getPosition());
        dto.setMotto(p.getMotto());
        dto.setMessage(p.getMessage());
        dto.setIsVisible(p.getIsVisible());
        userRepository.findById(p.getUserId()).ifPresent(u -> dto.setAvatar(u.getAvatar()));
        return dto;
    }
}
