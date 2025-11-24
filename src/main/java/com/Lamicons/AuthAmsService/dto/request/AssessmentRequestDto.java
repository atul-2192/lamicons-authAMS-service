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
public class AssessmentRequestDto {

    @NotBlank(message = "Assessment title is required")
    private String title;

    @NotNull(message = "Assessment date is required")
    private LocalDate date;

    @NotNull(message = "Batch ID is required")
    private UUID batchId;
}