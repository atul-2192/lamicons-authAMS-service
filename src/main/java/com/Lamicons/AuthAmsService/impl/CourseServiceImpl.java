package com.Lamicons.AuthAmsService.impl;

import com.Lamicons.AuthAmsService.dto.request.CourseRequestDto;
import com.Lamicons.AuthAmsService.dto.response.CourseResponseDto;
import com.Lamicons.AuthAmsService.entity.Course;
import com.Lamicons.AuthAmsService.exception.BadRequestException;
import com.Lamicons.AuthAmsService.exception.ResourceNotFoundException;
import com.Lamicons.AuthAmsService.repository.CourseRepository;
import com.Lamicons.AuthAmsService.service.CourseService;
import com.Lamicons.AuthAmsService.util.MapperUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class CourseServiceImpl implements CourseService {

    private final CourseRepository courseRepository;

    @Override
    @Transactional
    public CourseResponseDto createCourse(CourseRequestDto courseRequestDto) {
        log.info("CourseServiceImpl :: createCourse() :: validating :: course name: {}", courseRequestDto.getName());
        
        // Check if course name already exists
        if (courseRepository.existsByName(courseRequestDto.getName())) {
            log.warn("CourseServiceImpl :: createCourse() :: validation_failed :: course name already exists: {}", courseRequestDto.getName());
            throw new BadRequestException("Course with name '" + courseRequestDto.getName() + "' already exists");
        }

        log.debug("CourseServiceImpl :: createCourse() :: mapping :: request DTO to entity");
        Course course = MapperUtil.toCourseEntity(courseRequestDto);
        
        log.info("CourseServiceImpl :: createCourse() :: saving :: course entity: {}", course.getName());
        Course savedCourse = courseRepository.save(course);
        
        log.info("CourseServiceImpl :: createCourse() :: completed :: course created with ID: {}", savedCourse.getId());
        return MapperUtil.toCourseResponseDto(savedCourse);
    }

    @Override
    @Transactional(readOnly = true)
    public CourseResponseDto getCourseById(UUID id) {
        log.info("CourseServiceImpl :: getCourseById() :: fetching :: course with ID: {}", id);
        
        Course course = courseRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("CourseServiceImpl :: getCourseById() :: not_found :: course with ID: {}", id);
                    return new ResourceNotFoundException("Course", "id", id);
                });
        
        log.info("CourseServiceImpl :: getCourseById() :: completed :: course found: {}", course.getName());
        return MapperUtil.toCourseResponseDto(course);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CourseResponseDto> getAllCourses() {
        log.info("CourseServiceImpl :: getAllCourses() :: fetching :: all courses");
        
        List<Course> courses = courseRepository.findAll();
        log.info("CourseServiceImpl :: getAllCourses() :: mapping :: {} courses found", courses.size());
        
        List<CourseResponseDto> responseList = courses.stream()
                .map(MapperUtil::toCourseResponseDto)
                .toList();
        
        log.info("CourseServiceImpl :: getAllCourses() :: completed :: {} course DTOs mapped", responseList.size());
        return responseList;
    }

    @Override
    @Transactional
    public CourseResponseDto updateCourse(UUID id, CourseRequestDto courseRequestDto) {
        log.info("CourseServiceImpl :: updateCourse() :: updating :: course with ID: {} to name: {}", id, courseRequestDto.getName());
        
        Course existingCourse = courseRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("CourseServiceImpl :: updateCourse() :: not_found :: course with ID: {}", id);
                    return new ResourceNotFoundException("Course", "id", id);
                });

        log.debug("CourseServiceImpl :: updateCourse() :: validating :: name uniqueness for: {}", courseRequestDto.getName());
        // Check if the new name conflicts with another course
        if (!existingCourse.getName().equals(courseRequestDto.getName()) &&
            courseRepository.existsByName(courseRequestDto.getName())) {
            log.warn("CourseServiceImpl :: updateCourse() :: validation_failed :: course name already exists: {}", courseRequestDto.getName());
            throw new BadRequestException("Course with name '" + courseRequestDto.getName() + "' already exists");
        }

        log.debug("CourseServiceImpl :: updateCourse() :: updating_fields :: course: {}", existingCourse.getName());
        existingCourse.setName(courseRequestDto.getName());
        existingCourse.setDescription(courseRequestDto.getDescription());
        existingCourse.setTotalModules(courseRequestDto.getTotalModules());

        log.info("CourseServiceImpl :: updateCourse() :: saving :: updated course");
        Course updatedCourse = courseRepository.save(existingCourse);
        
        log.info("CourseServiceImpl :: updateCourse() :: completed :: course updated with ID: {}", updatedCourse.getId());
        return MapperUtil.toCourseResponseDto(updatedCourse);
    }

    @Override
    @Transactional
    public void deleteCourse(UUID id) {
        log.info("CourseServiceImpl :: deleteCourse() :: deleting :: course with ID: {}", id);
        
        Course course = courseRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("CourseServiceImpl :: deleteCourse() :: not_found :: course with ID: {}", id);
                    return new ResourceNotFoundException("Course", "id", id);
                });

        log.debug("CourseServiceImpl :: deleteCourse() :: removing :: course: {}", course.getName());
        courseRepository.delete(course);
        log.info("CourseServiceImpl :: deleteCourse() :: completed :: course deleted with ID: {}", id);
    }
}