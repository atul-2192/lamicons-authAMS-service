package com.Lamicons.AuthAmsService.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AttendanceRequestDto {

    @NotNull(message = "Student ID is required")
    private UUID studentId;

    @NotNull(message = "Batch ID is required")
    private UUID batchId;

    @NotNull(message = "Date is required")
    private LocalDate date;

    @NotNull(message = "Present status is required")
    private Boolean present;
}