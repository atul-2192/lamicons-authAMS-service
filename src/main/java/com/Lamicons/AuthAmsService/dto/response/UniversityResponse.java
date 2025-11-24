package com.Lamicons.AuthAmsService.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Response DTO for university information.
 * Contains university details and basic statistics.
 */
public record UniversityResponse(
        UUID id,
        String universityName,
        String code,
        String address,
        String contactEmail,
        String contactPhone,
        Boolean isActive,
        Integer totalBatches,
        
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        LocalDateTime createdAt,
        
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        LocalDateTime updatedAt
) {}