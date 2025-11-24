package com.Lamicons.AuthAmsService.controller;

import com.Lamicons.AuthAmsService.dto.APIResponse;
import com.Lamicons.AuthAmsService.dto.request.CourseRequestDto;
import com.Lamicons.AuthAmsService.dto.response.CourseResponseDto;
import com.Lamicons.AuthAmsService.service.CourseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/courses")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Course Management", description = "APIs for managing courses in the education system")
public class CourseController {

    private final CourseService courseService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('COORDINATOR')")
    @Operation(
            summary = "Create a new course",
            description = "Creates a new course with the provided details. Course name must be unique. Requires ADMIN or COORDINATOR role."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Course created successfully",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid input or course name already exists",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class)))
    })
    public ResponseEntity<APIResponse<CourseResponseDto>> createCourse(
            @Parameter(description = "Course details to be created", required = true)
            @Valid @RequestBody CourseRequestDto courseRequestDto,
            HttpServletRequest request) {
        
        log.info("CourseController :: createCourse() :: initiating :: {}", courseRequestDto.getName());
        
        CourseResponseDto response = courseService.createCourse(courseRequestDto);
        APIResponse<CourseResponseDto> apiResponse = APIResponse.success(
                response, 
                "Course created successfully", 
                request.getRequestURI()
        );
        
        log.info("CourseController :: createCourse() :: completed :: course with ID: {}", response.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(apiResponse);
    }

    @GetMapping("/{id}")
    @Operation(
            summary = "Get course by ID",
            description = "Retrieves a specific course by its unique identifier"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Course retrieved successfully",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class))),
            @ApiResponse(responseCode = "404", description = "Course not found",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class)))
    })
    public ResponseEntity<APIResponse<CourseResponseDto>> getCourseById(
            @Parameter(description = "Unique identifier of the course", required = true, example = "123e4567-e89b-12d3-a456-426614174000")
            @PathVariable UUID id,
            HttpServletRequest request) {
        
        log.info("CourseController :: getCourseById() :: fetching :: course with ID: {}", id);
        
        CourseResponseDto response = courseService.getCourseById(id);
        APIResponse<CourseResponseDto> apiResponse = APIResponse.success(
                response, 
                "Course retrieved successfully", 
                request.getRequestURI()
        );
        
        log.info("CourseController :: getCourseById() :: completed :: course: {}", response.getName());
        return ResponseEntity.ok(apiResponse);
    }

    @GetMapping
    @Operation(
            summary = "Get all courses",
            description = "Retrieves a list of all courses in the system"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Courses retrieved successfully",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class)))
    })
    public ResponseEntity<APIResponse<List<CourseResponseDto>>> getAllCourses(
            HttpServletRequest request) {
        
        log.info("CourseController :: getAllCourses() :: fetching :: all courses");
        
        List<CourseResponseDto> response = courseService.getAllCourses();
        APIResponse<List<CourseResponseDto>> apiResponse = APIResponse.success(
                response, 
                "Courses retrieved successfully", 
                request.getRequestURI()
        );
        
        log.info("CourseController :: getAllCourses() :: completed :: {} courses found", response.size());
        return ResponseEntity.ok(apiResponse);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('COORDINATOR')")
    @Operation(
            summary = "Update an existing course",
            description = "Updates an existing course with the provided details. Course name must remain unique. Requires ADMIN or COORDINATOR role."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Course updated successfully",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid input or course name already exists",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class))),
            @ApiResponse(responseCode = "404", description = "Course not found",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class)))
    })
    public ResponseEntity<APIResponse<CourseResponseDto>> updateCourse(
            @Parameter(description = "Unique identifier of the course to update", required = true, example = "123e4567-e89b-12d3-a456-426614174000")
            @PathVariable UUID id,
            @Parameter(description = "Updated course details", required = true)
            @Valid @RequestBody CourseRequestDto courseRequestDto,
            HttpServletRequest request) {
        
        log.info("CourseController :: updateCourse() :: updating :: course with ID: {} to name: {}", id, courseRequestDto.getName());
        
        CourseResponseDto response = courseService.updateCourse(id, courseRequestDto);
        APIResponse<CourseResponseDto> apiResponse = APIResponse.success(
                response, 
                "Course updated successfully", 
                request.getRequestURI()
        );
        
        log.info("CourseController :: updateCourse() :: completed :: course: {}", response.getName());
        return ResponseEntity.ok(apiResponse);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
            summary = "Delete a course",
            description = "Permanently deletes a course from the system. This action cannot be undone. Requires ADMIN role."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Course deleted successfully",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class))),
            @ApiResponse(responseCode = "404", description = "Course not found",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class)))
    })
    public ResponseEntity<APIResponse<String>> deleteCourse(
            @Parameter(description = "Unique identifier of the course to delete", required = true, example = "123e4567-e89b-12d3-a456-426614174000")
            @PathVariable UUID id,
            HttpServletRequest request) {
        
        log.info("CourseController :: deleteCourse() :: deleting :: course with ID: {}", id);
        
        courseService.deleteCourse(id);
        APIResponse<String> apiResponse = APIResponse.success(
                null, 
                "Course deleted successfully", 
                request.getRequestURI()
        );
        
        log.info("CourseController :: deleteCourse() :: completed :: course with ID: {} deleted", id);
        return ResponseEntity.ok(apiResponse);
    }
}