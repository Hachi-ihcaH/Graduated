package com.graduation.service;

import com.graduation.dto.BatchCreateRequest;
import com.graduation.dto.BatchCreateResponse;
import com.graduation.dto.PageResult;
import com.graduation.dto.StudentProfileDto;
import com.graduation.dto.StudentCreateRequest;
import com.graduation.entity.StudentProfile;
import com.graduation.entity.SysUser;
import com.graduation.repository.StudentProfileRepository;
import com.graduation.repository.SysUserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AdminService {

    private static final String ROLE_STUDENT = "ROLE_STUDENT";

    private final SysUserRepository userRepository;
    private final StudentProfileRepository profileRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminService(SysUserRepository userRepository, StudentProfileRepository profileRepository,
                        PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.profileRepository = profileRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /** 后台全部数据（含 is_visible=false）。保留供兼容。 */
    public List<StudentWithProfileDto> listAll() {
        return toStudentWithProfileList(userRepository.findAll().stream()
                .filter(u -> ROLE_STUDENT.equals(u.getRole()))
                .collect(Collectors.toList()));
    }

    /**
     * 分页+筛选查询。page 从 1 开始。
     * keyword 匹配账号、姓名；gradYear、companyType 精确匹配。
     */
    public PageResult<StudentWithProfileDto> listStudents(int page, int size,
                                                         String keyword, Integer gradYear, String companyType) {
        List<StudentWithProfileDto> all = listAll();
        String kw = (keyword != null && !keyword.trim().isEmpty()) ? keyword.trim().toLowerCase() : null;
        Integer year = (gradYear != null && !"".equals(gradYear)) ? gradYear : null;
        String type = (companyType != null && !companyType.trim().isEmpty()) ? companyType.trim() : null;

        List<StudentWithProfileDto> filtered = all.stream()
                .filter(dto -> {
                    if (kw != null) {
                        boolean match = (dto.getUsername() != null && dto.getUsername().toLowerCase().contains(kw))
                                || (dto.getProfile() != null && dto.getProfile().getRealName() != null
                                && dto.getProfile().getRealName().toLowerCase().contains(kw));
                        if (!match) return false;
                    }
                    if (year != null) {
                        Integer py = dto.getProfile() != null ? dto.getProfile().getGradYear() : null;
                        if (py == null || !year.equals(py)) return false;
                    }
                    if (type != null) {
                        String ct = dto.getProfile() != null ? dto.getProfile().getCompanyType() : null;
                        if (!type.equals(ct)) return false;
                    }
                    return true;
                })
                .collect(Collectors.toList());

        long total = filtered.size();
        int p = Math.max(1, page);
        int s = size <= 0 ? 10 : Math.min(size, 100);
        int from = (p - 1) * s;
        int to = Math.min(from + s, filtered.size());
        List<StudentWithProfileDto> content = from < filtered.size()
                ? new ArrayList<>(filtered.subList(from, to))
                : new ArrayList<>();

        return new PageResult<>(content, total, p, s);
    }

    private List<StudentWithProfileDto> toStudentWithProfileList(List<SysUser> users) {
        return users.stream().map(u -> {
            StudentWithProfileDto dto = new StudentWithProfileDto();
            dto.setUserId(u.getId());
            dto.setUsername(u.getUsername());
            dto.setAvatar(u.getAvatar());
            dto.setProfile(profileRepository.findByUserId(u.getId()).map(this::toDto).orElse(null));
            return dto;
        }).collect(Collectors.toList());
    }

    @Transactional
    public StudentWithProfileDto createStudent(StudentCreateRequest request) {
        if (userRepository.existsByUsername(request.getUsername().trim())) {
            throw new RuntimeException("账号已存在");
        }
        String pwd = request.getPassword();
        if (pwd == null || pwd.trim().length() < 6) {
            throw new RuntimeException("密码至少6位");
        }
        SysUser user = new SysUser();
        user.setUsername(request.getUsername().trim());
        user.setPassword(passwordEncoder.encode(pwd));
        user.setRole(ROLE_STUDENT);
        user = userRepository.save(user);

        StudentProfile profile = null;
        if (request.getRealName() != null && !request.getRealName().trim().isEmpty()) {
            profile = new StudentProfile();
            profile.setUserId(user.getId());
            profile.setRealName(request.getRealName().trim());
            profile.setIsVisible(true);
            profile = profileRepository.save(profile);
        }

        StudentWithProfileDto dto = new StudentWithProfileDto();
        dto.setUserId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setProfile(profile != null ? toDto(profile) : null);
        return dto;
    }

    /** 批量创建学生。逐条执行，单条失败不影响其他，返回成功/失败数与错误明细。 */
    public BatchCreateResponse batchCreateStudents(BatchCreateRequest request) {
        String defaultPwd = (request.getDefaultPassword() != null && request.getDefaultPassword().trim().length() >= 6)
                ? request.getDefaultPassword().trim()
                : "123456";
        List<BatchCreateResponse.ErrorItem> errors = new ArrayList<>();
        int successCount = 0;
        for (BatchCreateRequest.BatchStudentItem item : request.getItems()) {
            if (item.getUsername() == null || item.getUsername().trim().isEmpty()) continue;
            String pwd = (item.getPassword() != null && item.getPassword().trim().length() >= 6)
                    ? item.getPassword().trim()
                    : defaultPwd;
            StudentCreateRequest req = new StudentCreateRequest();
            req.setUsername(item.getUsername().trim());
            req.setPassword(pwd);
            req.setRealName(item.getRealName() != null ? item.getRealName().trim() : null);
            try {
                createStudent(req);
                successCount++;
            } catch (Exception e) {
                errors.add(new BatchCreateResponse.ErrorItem(item.getUsername(), e.getMessage()));
            }
        }
        BatchCreateResponse resp = new BatchCreateResponse();
        resp.setSuccessCount(successCount);
        resp.setFailCount(errors.size());
        resp.setErrors(errors);
        return resp;
    }

    @Transactional
    public void resetPassword(Long userId, String newPassword) {
        SysUser user = userRepository.findById(userId).orElseThrow(() -> new RuntimeException("用户不存在"));
        if (!ROLE_STUDENT.equals(user.getRole())) {
            throw new RuntimeException("只能重置学生密码");
        }
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }

    @Transactional
    public void deleteStudent(Long userId) {
        profileRepository.findByUserId(userId).ifPresent(profileRepository::delete);
        userRepository.findById(userId).ifPresent(userRepository::delete);
    }

    @Transactional
    public StudentProfileDto createProfile(Long userId, StudentProfileDto input) {
        if (!userRepository.existsById(userId)) throw new RuntimeException("用户不存在");
        if (profileRepository.existsByUserId(userId)) throw new RuntimeException("该学生已有档案，请使用编辑");
        StudentProfile p = new StudentProfile();
        p.setUserId(userId);
        setProfileFromDto(p, input);
        p.setIsVisible(input.getIsVisible() != null ? input.getIsVisible() : true);
        p = profileRepository.save(p);
        return toDto(p);
    }

    @Transactional
    public StudentProfileDto updateProfile(Long profileId, StudentProfileDto input) {
        StudentProfile p = profileRepository.findById(profileId).orElseThrow(() -> new RuntimeException("档案不存在"));
        setProfileFromDto(p, input);
        if (input.getIsVisible() != null) p.setIsVisible(input.getIsVisible());
        p = profileRepository.save(p);
        return toDto(p);
    }

    @Transactional
    public void toggleVisible(Long id) {
        StudentProfile p = profileRepository.findById(id).orElseThrow(() -> new RuntimeException("档案不存在"));
        p.setIsVisible(Boolean.FALSE.equals(p.getIsVisible()));
        profileRepository.save(p);
    }

    private void setProfileFromDto(StudentProfile p, StudentProfileDto d) {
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

    public static class StudentWithProfileDto {
        private Long userId;
        private String username;
        private String avatar;
        private StudentProfileDto profile;

        public Long getUserId() { return userId; }
        public void setUserId(Long userId) { this.userId = userId; }
        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }
        public String getAvatar() { return avatar; }
        public void setAvatar(String avatar) { this.avatar = avatar; }
        public StudentProfileDto getProfile() { return profile; }
        public void setProfile(StudentProfileDto profile) { this.profile = profile; }
    }
}
