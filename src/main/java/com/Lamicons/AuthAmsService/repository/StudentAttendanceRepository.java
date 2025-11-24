package com.Lamicons.AuthAmsService.repository;

import com.Lamicons.AuthAmsService.entity.StudentAttendance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface StudentAttendanceRepository extends JpaRepository<StudentAttendance, UUID> {
    
    List<StudentAttendance> findByStudentId(UUID studentId);
    
    List<StudentAttendance> findByBatchId(UUID batchId);
    
    List<StudentAttendance> findByDate(LocalDate date);
    
    Optional<StudentAttendance> findByStudentIdAndBatchIdAndDate(UUID studentId, UUID batchId, LocalDate date);
    
    List<StudentAttendance> findByStudentIdOrderByDateDesc(UUID studentId);
    
    boolean existsByStudentIdAndBatchIdAndDate(UUID studentId, UUID batchId, LocalDate date);
}