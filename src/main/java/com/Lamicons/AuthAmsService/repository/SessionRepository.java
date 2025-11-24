package com.Lamicons.AuthAmsService.repository;

import com.Lamicons.AuthAmsService.entity.Instructor;
import com.Lamicons.AuthAmsService.entity.Session;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Repository
public interface SessionRepository extends JpaRepository<Session, UUID> {
    
    List<Session> findByBatchId(UUID batchId);
    
    List<Session> findBySessionDate(LocalDate sessionDate);
    
    List<Session> findByBatchIdOrderBySessionDateAsc(UUID batchId);
    
    // Updated to use Instructor entity instead of instructor name
    List<Session> findByInstructor(Instructor instructor);
    
    List<Session> findByInstructorId(UUID instructorId);
}