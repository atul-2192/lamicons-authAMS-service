package com.Lamicons.AuthAmsService.service;

import com.Lamicons.AuthAmsService.dto.request.StudentAssessmentRequestDto;
import com.Lamicons.AuthAmsService.dto.response.StudentAssessmentResponseDto;

import java.util.List;
import java.util.UUID;

public interface StudentAssessmentService {
    
    StudentAssessmentResponseDto createStudentAssessment(StudentAssessmentRequestDto studentAssessmentRequestDto);
    
    StudentAssessmentResponseDto getStudentAssessmentById(UUID id);
    
    List<StudentAssessmentResponseDto> getAllStudentAssessments();
    
    List<StudentAssessmentResponseDto> getStudentAssessmentsByStudentId(UUID studentId);
    
    List<StudentAssessmentResponseDto> getStudentAssessmentsByAssessmentId(UUID assessmentId);
    
    StudentAssessmentResponseDto updateStudentAssessment(UUID id, StudentAssessmentRequestDto studentAssessmentRequestDto);
    
    void deleteStudentAssessment(UUID id);
}