package com.Lamicons.AuthAmsService.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ResourceResponseDto {

    private UUID id;
    private String title;
    private String type;
    private String url;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private UUID batchId;
    private String batchName;
}