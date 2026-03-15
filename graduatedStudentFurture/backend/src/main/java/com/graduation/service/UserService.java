package com.graduation.service;

import com.graduation.dto.StudentProfileDto;
import com.graduation.dto.UserMeDto;
import com.graduation.entity.StudentProfile;
import com.graduation.entity.SysUser;
import com.graduation.repository.StudentProfileRepository;
import com.graduation.repository.SysUserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private static final String ROLE_STUDENT = "ROLE_STUDENT";

    private final SysUserRepository userRepository;
    private final StudentProfileRepository profileRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(SysUserRepository userRepository, StudentProfileRepository profileRepository,
                       PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.profileRepository = profileRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public UserMeDto getMe(Long userId, String role) {
        SysUser u = userRepository.findById(userId).orElse(null);
        if (u == null) return null;
        UserMeDto dto = new UserMeDto();
        dto.setId(u.getId());
        dto.setUsername(u.getUsername());
        dto.setDisplayName(u.getDisplayName());
        dto.setRole(u.getRole());
        dto.setAvatar(u.getAvatar());
        dto.setIntro(u.getIntro());
        dto.setResearchDirection(u.getResearchDirection());
        if (ROLE_STUDENT.equals(role)) {
            profileRepository.findByUserId(userId).ifPresent(p -> dto.setProfile(toDto(p)));
        }
        return dto;
    }

    @Transactional
    public UserMeDto updateMe(Long userId, String role, UserMeDto input) {
        SysUser u = userRepository.findById(userId).orElseThrow(() -> new RuntimeException("用户不存在"));
        if (input.getAvatar() != null) u.setAvatar(input.getAvatar());
        if (input.getIntro() != null) u.setIntro(input.getIntro());
        if (input.getDisplayName() != null) u.setDisplayName(input.getDisplayName().trim());
        if (input.getResearchDirection() != null) u.setResearchDirection(input.getResearchDirection().trim());
        userRepository.saveAndFlush(u);

        if (ROLE_STUDENT.equals(role) && input.getProfile() != null) {
            StudentProfile p = profileRepository.findByUserId(userId).orElseGet(() -> {
                StudentProfile newP = new StudentProfile();
                newP.setUserId(userId);
                return newP;
            });
            StudentProfileDto d = input.getProfile();
            if (d.getRealName() != null) p.setRealName(d.getRealName());
            if (d.getGender() != null) p.setGender(d.getGender());
            if (d.getGradYear() != null) p.setGradYear(d.getGradYear());
            if (d.getDegree() != null) p.setDegree(d.getDegree());
            if (d.getCompany() != null) p.setCompany(d.getCompany());
            if (d.getCompanyType() != null) p.setCompanyType(d.getCompanyType());
            if (d.getContact() != null) p.setContact(d.getContact());
            if (d.getPosition() != null) p.setPosition(d.getPosition());
            if (d.getMotto() != null) p.setMotto(d.getMotto());
            if (d.getMessage() != null) p.setMessage(d.getMessage());
            profileRepository.save(p);
        }
        return getMe(userId, role);
    }

    @Transactional
    public void updatePassword(Long userId, String newPassword) {
        SysUser u = userRepository.findById(userId).orElseThrow(() -> new RuntimeException("用户不存在"));
        u.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(u);
    }

    /**
     * 修改登录账号和/或密码：需校验旧账号、旧密码；可选新账号，必填新密码。
     */
    @Transactional
    public void updateAccountAndPassword(Long userId, String oldUsername, String oldPassword,
                                         String newUsername, String newPassword) {
        SysUser u = userRepository.findById(userId).orElseThrow(() -> new RuntimeException("用户不存在"));
        String currentUsername = u.getUsername() != null ? u.getUsername().trim() : "";
        String oUser = oldUsername != null ? oldUsername.trim() : "";
        String oPwd = oldPassword != null ? oldPassword : "";

        if (!currentUsername.equals(oUser)) {
            throw new RuntimeException("当前账号输入错误");
        }
        if (!passwordEncoder.matches(oPwd, u.getPassword())) {
            throw new RuntimeException("当前密码输入错误");
        }
        if (newPassword == null || newPassword.trim().isEmpty()) {
            throw new RuntimeException("新密码不能为空");
        }

        String nUser = newUsername != null ? newUsername.trim() : "";
        if (!nUser.isEmpty()) {
            if (nUser.equals(currentUsername)) {
                throw new RuntimeException("新账号不能与当前账号相同");
            }
            if (userRepository.existsByUsername(nUser)) {
                throw new RuntimeException("该新账号已被使用");
            }
            u.setUsername(nUser);
        }
        u.setPassword(passwordEncoder.encode(newPassword.trim()));
        userRepository.save(u);
    }

    private StudentProfileDto toDto(StudentProfile p) {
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
        return dto;
    }
}
