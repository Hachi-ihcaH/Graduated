package com.graduation.service;

import com.graduation.dto.StudentProfileDto;
import com.graduation.entity.StudentProfile;
import com.graduation.repository.StudentProfileRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StudentService {

    private final StudentProfileRepository profileRepository;

    public StudentService(StudentProfileRepository profileRepository) {
        this.profileRepository = profileRepository;
    }

    public StudentProfileDto getMyInfo(Long userId) {
        return profileRepository.findByUserId(userId)
                .map(this::toDto)
                .orElse(new StudentProfileDto());
    }

    @Transactional
    public StudentProfileDto updateMyInfo(Long userId, StudentProfileDto dto) {
        StudentProfile p = profileRepository.findByUserId(userId).orElseGet(() -> {
            StudentProfile newP = new StudentProfile();
            newP.setUserId(userId);
            return newP;
        });
        if (dto.getRealName() != null) p.setRealName(dto.getRealName());
        if (dto.getGender() != null) p.setGender(dto.getGender());
        if (dto.getGradYear() != null) p.setGradYear(dto.getGradYear());
        if (dto.getDegree() != null) p.setDegree(dto.getDegree());
        if (dto.getCompany() != null) p.setCompany(dto.getCompany());
        if (dto.getCompanyType() != null) p.setCompanyType(dto.getCompanyType());
        if (dto.getContact() != null) p.setContact(dto.getContact());
        if (dto.getPosition() != null) p.setPosition(dto.getPosition());
        if (dto.getMotto() != null) p.setMotto(dto.getMotto());
        if (dto.getMessage() != null) p.setMessage(dto.getMessage());
        p = profileRepository.save(p);
        return toDto(p);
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
