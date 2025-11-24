package com.Lamicons.AuthAmsService.repository;

import com.Lamicons.AuthAmsService.entity.StudentAssessment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface StudentAssessmentRepository extends JpaRepository<StudentAssessment, UUID> {
    
    List<StudentAssessment> findByStudentId(UUID studentId);
    
    List<StudentAssessment> findByAssessmentId(UUID assessmentId);
    
    Optional<StudentAssessment> findByStudentIdAndAssessmentId(UUID studentId, UUID assessmentId);
    
    List<StudentAssessment> findByStudentIdOrderByAssessmentDateAsc(UUID studentId);
    
    boolean existsByStudentIdAndAssessmentId(UUID studentId, UUID assessmentId);
}