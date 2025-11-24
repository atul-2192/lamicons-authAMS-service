package com.Lamicons.AuthAmsService.repository;

import com.Lamicons.AuthAmsService.entity.Resource;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ResourceRepository extends JpaRepository<Resource, UUID> {
    
    List<Resource> findByBatchId(UUID batchId);
    
    List<Resource> findByType(String type);
    
    List<Resource> findByBatchIdAndType(UUID batchId, String type);
}