package com.graduation.repository;

import com.graduation.entity.StudentProfile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface StudentProfileRepository extends JpaRepository<StudentProfile, Long> {

    List<StudentProfile> findByIsVisibleTrueOrderByGradYearAscRealNameAsc();

    Optional<StudentProfile> findByUserId(Long userId);

    List<StudentProfile> findAllByOrderByGradYearAscRealNameAsc();

    boolean existsByUserId(Long userId);
}
