package com.Lamicons.AuthAmsService.service;

import com.Lamicons.AuthAmsService.dto.request.AttendanceRequestDto;
import com.Lamicons.AuthAmsService.dto.response.AttendanceResponseDto;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface AttendanceService {
    
    AttendanceResponseDto createAttendance(AttendanceRequestDto attendanceRequestDto);
    
    AttendanceResponseDto getAttendanceById(UUID id);
    
    List<AttendanceResponseDto> getAllAttendance();
    
    List<AttendanceResponseDto> getAttendanceByStudentId(UUID studentId);
    
    List<AttendanceResponseDto> getAttendanceByBatchId(UUID batchId);
    
    List<AttendanceResponseDto> getAttendanceByDate(LocalDate date);
    
    AttendanceResponseDto updateAttendance(UUID id, AttendanceRequestDto attendanceRequestDto);
    
    void deleteAttendance(UUID id);
}