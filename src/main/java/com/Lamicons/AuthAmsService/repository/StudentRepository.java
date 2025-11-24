package com.Lamicons.AuthAmsService.repository;

import com.Lamicons.AuthAmsService.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface StudentRepository extends JpaRepository<Student, UUID> {
    
    Optional<Student> findByUniversityId(String universityId);
    
    Optional<Student> findByEmail(String email);
    
    Optional<Student> findByUniversityIdAndEmail(String universityId, String email);
    
    List<Student> findByBatchId(UUID batchId);
    
    boolean existsByUniversityId(String universityId);
    
    boolean existsByEmail(String email);
    
    boolean existsByUniversityIdAndEmail(String universityId, String email);
}