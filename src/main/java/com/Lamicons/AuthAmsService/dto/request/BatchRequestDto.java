package com.Lamicons.AuthAmsService.dto.request;

import jakarta.validation.constraints.NotBlank;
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
public class BatchRequestDto {

    @NotBlank(message = "Batch name is required")
    private String batchName;

    private LocalDate startDate;

    private LocalDate endDate;

    @NotNull(message = "Course ID is required")
    private UUID courseId;
}