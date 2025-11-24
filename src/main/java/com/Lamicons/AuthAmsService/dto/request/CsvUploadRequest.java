package com.Lamicons.AuthAmsService.dto.request;

import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;

/**
 * Request DTO for CSV upload.
 * Used for bulk student onboarding.
 */
public record CsvUploadRequest(
        @NotNull(message = "University ID is required")
        UUID universityId,
        
        @NotNull(message = "Batch ID is required")
        UUID batchId,
        
        @NotNull(message = "CSV file is required")
        MultipartFile csvFile
) {}