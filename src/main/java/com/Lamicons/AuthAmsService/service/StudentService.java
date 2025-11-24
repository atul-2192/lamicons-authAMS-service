package com.Lamicons.AuthAmsService.service;

import com.Lamicons.AuthAmsService.dto.request.StudentRequestDto;
import com.Lamicons.AuthAmsService.dto.response.StudentResponseDto;

import java.util.List;
import java.util.UUID;

public interface StudentService {
    
    StudentResponseDto createStudent(StudentRequestDto studentRequestDto);
    
    StudentResponseDto getStudentById(UUID id);
    
    List<StudentResponseDto> getAllStudents();
    
    List<StudentResponseDto> getStudentsByBatchId(UUID batchId);
    
    StudentResponseDto updateStudent(UUID id, StudentRequestDto studentRequestDto);
    
    void deleteStudent(UUID id);
}