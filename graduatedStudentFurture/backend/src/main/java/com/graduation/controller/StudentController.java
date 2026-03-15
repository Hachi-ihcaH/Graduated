package com.graduation.controller;

import com.graduation.dto.StudentProfileDto;
import com.graduation.security.CurrentUser;
import com.graduation.service.StudentService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/student")
public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @GetMapping("/info")
    public StudentProfileDto getMyInfo(@AuthenticationPrincipal CurrentUser user) {
        if (user == null || user.getUserId() == null) throw new RuntimeException("未登录");
        return studentService.getMyInfo(user.getUserId());
    }

    @PutMapping("/update")
    public StudentProfileDto update(@AuthenticationPrincipal CurrentUser user, @RequestBody StudentProfileDto dto) {
        if (user == null || user.getUserId() == null) throw new RuntimeException("未登录");
        return studentService.updateMyInfo(user.getUserId(), dto);
    }
}
