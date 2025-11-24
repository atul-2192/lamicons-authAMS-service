package com.Lamicons.AuthAmsService.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AttendanceResponseDto {

    private UUID id;
    private LocalDate date;
    private Boolean present;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private UUID studentId;
    private String studentName;
    private UUID batchId;
    private String batchName;
}