package com.Lamicons.AuthAmsService.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * StudentProfile entity representing student-specific information.
 * Maps to a User and contains academic data.
 */
@Entity
@Table(name = "student_profiles", indexes = {
    @Index(name = "idx_student_user", columnList = "user_id"),
    @Index(name = "idx_student_batch", columnList = "batch_id")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StudentProfile {

    @Id
    @Column(name = "user_id")
    private UUID userId;

    @Column(name = "batch_id", nullable = false)
    private UUID batchId;

    @Column(name = "average_score", precision = 5, scale = 2)
    @Builder.Default
    private BigDecimal averageScore = BigDecimal.ZERO;

    @Column(name = "attendance_rate", precision = 5, scale = 2)
    @Builder.Default
    private BigDecimal attendanceRate = BigDecimal.ZERO;

    @Column(name = "consistency_score", precision = 5, scale = 2)
    @Builder.Default
    private BigDecimal consistencyScore = BigDecimal.ZERO;

    @Column(name = "total_assessments")
    @Builder.Default
    private Integer totalAssessments = 0;

    @Column(name = "completed_assessments")
    @Builder.Default
    private Integer completedAssessments = 0;

    @Column(name = "enrollment_date", nullable = false)
    @Builder.Default
    private LocalDateTime enrollmentDate = LocalDateTime.now();

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    // One-to-one relationship with User
    @OneToOne(fetch = FetchType.LAZY)
    @MapsId
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // Many-to-one relationship with Batch
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "batch_id", nullable = false, insertable = false, updatable = false)
    private Batch batch;

    // Note: StudentAssessment relationship managed through Student entity
    // Remove direct mapping until proper relationship is established

    // Note: StudentAttendance relationship managed through Student entity
    // Remove direct mapping until proper relationship is established

    /**
     * Helper method to calculate completion percentage
     */
    public BigDecimal getCompletionPercentage() {
        if (totalAssessments == 0) {
            return BigDecimal.ZERO;
        }
        return BigDecimal.valueOf(completedAssessments)
                .divide(BigDecimal.valueOf(totalAssessments), 2, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100));
    }

    /**
     * Helper method to update average score
     */
    public void updateAverageScore(BigDecimal newScore) {
        if (averageScore.compareTo(BigDecimal.ZERO) == 0) {
            this.averageScore = newScore;
        } else {
            this.averageScore = averageScore.add(newScore)
                    .divide(BigDecimal.valueOf(2), 2, RoundingMode.HALF_UP);
        }
    }

    /**
     * Helper method to increment completed assessments
     */
    public void incrementCompletedAssessments() {
        this.completedAssessments++;
    }

    /**
     * Helper method to add total assessments
     */
    public void addTotalAssessments(int count) {
        this.totalAssessments += count;
    }

    /**
     * Helper method to check if student is performing well
     */
    public boolean isPerformingWell() {
        return averageScore.compareTo(BigDecimal.valueOf(75)) >= 0 &&
               attendanceRate.compareTo(BigDecimal.valueOf(80)) >= 0;
    }
}