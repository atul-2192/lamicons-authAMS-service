package com.Lamicons.AuthAmsService.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Response DTO for CSV upload operations.
 * Contains upload results and any errors.
 */
public record CsvUploadResponse(
        boolean success,
        String message,
        int totalRows,
        int successfulRows,
        int failedRows,
        
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        LocalDateTime processedAt,
        
        List<String> errors,
        List<StudentCreationResult> results
) {
    
    /**
     * Nested record for individual student creation results.
     */
    public record StudentCreationResult(
            int serialNumber,
            String name,
            String universityId,
            String email,
            boolean success,
            String error
    ) {}
}