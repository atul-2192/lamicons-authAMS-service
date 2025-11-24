package com.Lamicons.AuthAmsService.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Response DTO for student profile information.
 * Contains student academic data.
 */
public record StudentProfileResponse(
        UUID userId,
        UUID batchId,
        String userName,
        String userEmail,
        String universityId,
        String batchName,
        String courseName,
        BigDecimal averageScore,
        BigDecimal attendanceRate,
        BigDecimal consistencyScore,
        Integer totalAssessments,
        Integer completedAssessments,
        BigDecimal completionPercentage,
        
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        LocalDateTime enrollmentDate,
        
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        LocalDateTime createdAt,
        
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        LocalDateTime updatedAt
) {}