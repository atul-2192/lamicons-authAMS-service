package com.Lamicons.AuthAmsService.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StudentAssessmentResponseDto {

    private UUID id;
    private BigDecimal score;
    private Boolean passed;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private UUID studentId;
    private String studentName;
    private UUID assessmentId;
    private String assessmentTitle;
}