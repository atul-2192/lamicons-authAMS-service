package com.Lamicons.AuthAmsService.repository;

import com.Lamicons.AuthAmsService.entity.StudentProfile;
import com.Lamicons.AuthAmsService.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository interface for StudentProfile entity operations.
 * Provides data access methods for student profile management.
 */
@Repository
public interface StudentProfileRepository extends JpaRepository<StudentProfile, UUID> {

    /**
     * Find student profile by user
     */
    Optional<StudentProfile> findByUser(User user);

    /**
     * Find student profile by user ID
     */
    Optional<StudentProfile> findByUserId(UUID userId);

    /**
     * Find student profiles by batch ID
     */
    List<StudentProfile> findByBatchId(UUID batchId);

    /**
     * Find student profiles by batch ID with user data
     */
    @Query("SELECT sp FROM StudentProfile sp JOIN FETCH sp.user WHERE sp.batchId = :batchId")
    List<StudentProfile> findByBatchIdWithUser(@Param("batchId") UUID batchId);

    /**
     * Find top performing students by average score
     */
    @Query("SELECT sp FROM StudentProfile sp WHERE sp.averageScore >= :minScore ORDER BY sp.averageScore DESC")
    List<StudentProfile> findTopPerformingStudents(@Param("minScore") BigDecimal minScore);

    /**
     * Find students with low attendance
     */
    @Query("SELECT sp FROM StudentProfile sp WHERE sp.attendanceRate < :maxRate ORDER BY sp.attendanceRate ASC")
    List<StudentProfile> findStudentsWithLowAttendance(@Param("maxRate") BigDecimal maxRate);

    /**
     * Find students by performance criteria
     */
    @Query("SELECT sp FROM StudentProfile sp WHERE sp.averageScore >= :minScore AND sp.attendanceRate >= :minAttendance")
    List<StudentProfile> findHighPerformingStudents(@Param("minScore") BigDecimal minScore, 
                                                   @Param("minAttendance") BigDecimal minAttendance);

    /**
     * Get batch statistics
     */
    @Query("SELECT AVG(sp.averageScore), AVG(sp.attendanceRate), COUNT(sp) FROM StudentProfile sp WHERE sp.batchId = :batchId")
    Object[] getBatchStatistics(@Param("batchId") UUID batchId);

    /**
     * Count students in batch
     */
    long countByBatchId(UUID batchId);

    /**
     * Find students needing attention (low scores or attendance)
     */
    @Query("SELECT sp FROM StudentProfile sp WHERE sp.averageScore < :scoreThreshold OR sp.attendanceRate < :attendanceThreshold")
    List<StudentProfile> findStudentsNeedingAttention(@Param("scoreThreshold") BigDecimal scoreThreshold,
                                                     @Param("attendanceThreshold") BigDecimal attendanceThreshold);

    /**
     * Find recently enrolled students
     */
    @Query("SELECT sp FROM StudentProfile sp WHERE sp.enrollmentDate >= :fromDate ORDER BY sp.enrollmentDate DESC")
    List<StudentProfile> findRecentlyEnrolledStudents(@Param("fromDate") java.time.LocalDateTime fromDate);

    /**
     * Check if user has student profile
     */
    boolean existsByUser(User user);

    /**
     * Check if user ID has student profile
     */
    boolean existsByUserId(UUID userId);

    /**
     * Get completion rates for batch
     */
    @Query("SELECT sp.completedAssessments, sp.totalAssessments FROM StudentProfile sp WHERE sp.batchId = :batchId")
    List<Object[]> getCompletionRatesForBatch(@Param("batchId") UUID batchId);
}