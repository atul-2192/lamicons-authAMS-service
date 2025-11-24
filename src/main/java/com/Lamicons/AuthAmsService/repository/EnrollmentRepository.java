package com.Lamicons.AuthAmsService.repository;

import com.Lamicons.AuthAmsService.entity.Enrollment;
import com.Lamicons.AuthAmsService.entity.Student;
import com.Lamicons.AuthAmsService.entity.Batch;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository interface for Enrollment entity operations.
 * Provides data access methods for enrollment management.
 */
@Repository
public interface EnrollmentRepository extends JpaRepository<Enrollment, UUID> {

    /**
     * Find enrollment by student and batch
     */
    Optional<Enrollment> findByStudentAndBatch(Student student, Batch batch);

    /**
     * Find all enrollments by student
     */
    List<Enrollment> findByStudent(Student student);

    /**
     * Find all enrollments by batch
     */
    List<Enrollment> findByBatch(Batch batch);

    /**
     * Find enrollments by status
     */
    List<Enrollment> findByStatus(Enrollment.EnrollmentStatus status);

    /**
     * Find active enrollments by student
     */
    @Query("SELECT e FROM Enrollment e WHERE e.student = :student AND e.status = 'ACTIVE'")
    List<Enrollment> findActiveEnrollmentsByStudent(@Param("student") Student student);

    /**
     * Find active enrollments by batch
     */
    @Query("SELECT e FROM Enrollment e WHERE e.batch = :batch AND e.status = 'ACTIVE'")
    List<Enrollment> findActiveEnrollmentsByBatch(@Param("batch") Batch batch);

    /**
     * Check if student is enrolled in batch
     */
    boolean existsByStudentAndBatch(Student student, Batch batch);

    /**
     * Check if student has active enrollment in batch
     */
    @Query("SELECT COUNT(e) > 0 FROM Enrollment e WHERE e.student = :student AND e.batch = :batch AND e.status = 'ACTIVE'")
    boolean hasActiveEnrollment(@Param("student") Student student, @Param("batch") Batch batch);

    /**
     * Count enrollments by batch and status
     */
    long countByBatchAndStatus(Batch batch, Enrollment.EnrollmentStatus status);
}