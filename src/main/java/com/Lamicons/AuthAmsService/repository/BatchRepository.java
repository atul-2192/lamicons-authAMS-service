package com.Lamicons.AuthAmsService.repository;

import com.Lamicons.AuthAmsService.entity.Batch;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface BatchRepository extends JpaRepository<Batch, UUID> {
    
    Optional<Batch> findByBatchName(String batchName);
    
    List<Batch> findByCourseId(UUID courseId);
    
    boolean existsByBatchName(String batchName);
}