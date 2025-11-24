package com.Lamicons.AuthAmsService.service;

import com.Lamicons.AuthAmsService.dto.request.AssessmentRequestDto;
import com.Lamicons.AuthAmsService.dto.response.AssessmentResponseDto;

import java.util.List;
import java.util.UUID;

public interface AssessmentService {
    
    AssessmentResponseDto createAssessment(AssessmentRequestDto assessmentRequestDto);
    
    AssessmentResponseDto getAssessmentById(UUID id);
    
    List<AssessmentResponseDto> getAllAssessments();
    
    List<AssessmentResponseDto> getAssessmentsByBatchId(UUID batchId);
    
    AssessmentResponseDto updateAssessment(UUID id, AssessmentRequestDto assessmentRequestDto);
    
    void deleteAssessment(UUID id);
}