package com.Lamicons.AuthAmsService.service;

import com.Lamicons.AuthAmsService.dto.request.BatchRequestDto;
import com.Lamicons.AuthAmsService.dto.response.BatchResponseDto;

import java.util.List;
import java.util.UUID;

public interface BatchService {
    
    BatchResponseDto createBatch(BatchRequestDto batchRequestDto);
    
    BatchResponseDto getBatchById(UUID id);
    
    List<BatchResponseDto> getAllBatches();
    
    List<BatchResponseDto> getBatchesByCourseId(UUID courseId);
    
    BatchResponseDto updateBatch(UUID id, BatchRequestDto batchRequestDto);
    
    void deleteBatch(UUID id);
}