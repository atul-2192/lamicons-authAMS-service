package com.Lamicons.AuthAmsService.repository;

import com.Lamicons.AuthAmsService.entity.Assessment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface AssessmentRepository extends JpaRepository<Assessment, UUID> {
    
    List<Assessment> findByBatchId(UUID batchId);
    
    List<Assessment> findByBatchIdOrderByDateAsc(UUID batchId);
}