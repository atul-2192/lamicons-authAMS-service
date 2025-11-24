package com.Lamicons.AuthAmsService.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Response DTO for batch information.
 * Contains batch details and statistics.
 */
public record BatchResponse(
        UUID batchId,
        String batchName,
        String courseName,
        UUID universityId,
        String universityName,
        
        @JsonFormat(pattern = "yyyy-MM-dd")
        LocalDate startDate,
        
        @JsonFormat(pattern = "yyyy-MM-dd")
        LocalDate endDate,
        
        UUID instructorId,
        Integer maxCapacity,
        Integer currentEnrollment,
        Boolean isActive,
        Boolean isCurrentlyRunning,
        
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        LocalDateTime createdAt,
        
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        LocalDateTime updatedAt
) {}