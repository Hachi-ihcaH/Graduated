package com.graduation.controller;

import com.graduation.dto.BatchCreateRequest;
import com.graduation.dto.BatchCreateResponse;
import com.graduation.dto.PageResult;
import com.graduation.dto.StudentProfileDto;
import com.graduation.dto.StudentCreateRequest;
import com.graduation.service.AdminService;
import javax.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    /** @deprecated 仅用于前端筛选选项（如年份下拉）。列表请使用 GET /api/admin/students 分页接口。 */
    @Deprecated
    @GetMapping("/all")
    public List<AdminService.StudentWithProfileDto> listAll() {
        return adminService.listAll();
    }

    /** 分页+筛选。page/size 从 1 开始；keyword/gradYear/companyType 可选。 */
    @GetMapping("/students")
    public PageResult<AdminService.StudentWithProfileDto> listStudents(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer gradYear,
            @RequestParam(required = false) String companyType) {
        return adminService.listStudents(page, size, keyword, gradYear, companyType);
    }

    @PostMapping("/students")
    public AdminService.StudentWithProfileDto createStudent(@Valid @RequestBody StudentCreateRequest request) {
        return adminService.createStudent(request);
    }

    @PostMapping("/students/batch")
    public BatchCreateResponse batchCreateStudents(@Valid @RequestBody BatchCreateRequest request) {
        return adminService.batchCreateStudents(request);
    }

    @PatchMapping("/students/{userId}/password")
    public void resetPassword(@PathVariable Long userId, @RequestBody Map<String, String> body) {
        String newPassword = body != null ? body.get("password") : null;
        if (newPassword == null || newPassword.trim().isEmpty()) {
            throw new RuntimeException("新密码不能为空");
        }
        adminService.resetPassword(userId, newPassword);
    }

    @DeleteMapping("/students/{userId}")
    public void deleteStudent(@PathVariable Long userId) {
        adminService.deleteStudent(userId);
    }

    @PostMapping("/students/{userId}/profile")
    public StudentProfileDto createProfile(@PathVariable Long userId, @RequestBody StudentProfileDto dto) {
        return adminService.createProfile(userId, dto);
    }

    @PutMapping("/profiles/{id}")
    public StudentProfileDto updateProfile(@PathVariable Long id, @RequestBody StudentProfileDto dto) {
        return adminService.updateProfile(id, dto);
    }

    @PatchMapping("/visible/{id}")
    public void toggleVisible(@PathVariable Long id) {
        adminService.toggleVisible(id);
    }
}
