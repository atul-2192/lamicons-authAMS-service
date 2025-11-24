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
public class SessionRequestDto {

    @NotNull(message = "Session date is required")
    private LocalDate sessionDate;

    private String topic;

    private String instructorName;

    @NotNull(message = "Batch ID is required")
    private UUID batchId;
}