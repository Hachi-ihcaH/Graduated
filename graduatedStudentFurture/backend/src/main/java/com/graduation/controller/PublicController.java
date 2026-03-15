package com.graduation.controller;

import com.graduation.dto.MentorDto;
import com.graduation.dto.StudentProfileDto;
import com.graduation.service.PublicService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/public")
public class PublicController {

    private final PublicService publicService;

    public PublicController(PublicService publicService) {
        this.publicService = publicService;
    }

    @GetMapping("/all")
    public List<StudentProfileDto> all(
            @RequestParam(required = false) Integer gradYear,
            @RequestParam(required = false) String companyType) {
        return publicService.listVisible(gradYear, companyType);
    }

    @GetMapping("/detail/{id}")
    public StudentProfileDto detail(@PathVariable Long id) {
        return publicService.getDetail(id);
    }

    @GetMapping("/mentor")
    public ResponseEntity<MentorDto> mentor() {
        MentorDto dto = publicService.getMentor();
        return ResponseEntity.ok()
                .header("Cache-Control", "no-store, no-cache, must-revalidate")
                .header("Pragma", "no-cache")
                .body(dto);
    }
}
