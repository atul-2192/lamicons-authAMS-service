package com.Lamicons.AuthAmsService.service;

import com.Lamicons.AuthAmsService.dto.request.CourseRequestDto;
import com.Lamicons.AuthAmsService.dto.response.CourseResponseDto;

import java.util.List;
import java.util.UUID;

public interface CourseService {
    
    CourseResponseDto createCourse(CourseRequestDto courseRequestDto);
    
    CourseResponseDto getCourseById(UUID id);
    
    List<CourseResponseDto> getAllCourses();
    
    CourseResponseDto updateCourse(UUID id, CourseRequestDto courseRequestDto);
    
    void deleteCourse(UUID id);
}