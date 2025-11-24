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
public class StudentResponseDto {

    private UUID id;
    private String universityId;
    private String name;
    private String email;
    private BigDecimal averageScore;
    private BigDecimal attendanceRate;
    private BigDecimal consistencyScore;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private UUID batchId;
    private String batchName;
}