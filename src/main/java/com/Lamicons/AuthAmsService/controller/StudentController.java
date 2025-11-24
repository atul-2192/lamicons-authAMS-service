package com.Lamicons.AuthAmsService.controller;

import com.Lamicons.AuthAmsService.dto.APIResponse;
import com.Lamicons.AuthAmsService.dto.request.StudentRequestDto;
import com.Lamicons.AuthAmsService.dto.response.StudentResponseDto;
import com.Lamicons.AuthAmsService.service.StudentService;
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
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/students")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Student Management", description = "APIs for managing students in the education system")
public class StudentController {

    private final StudentService studentService;

    @PostMapping
    @Operation(
            summary = "Create a new student",
            description = "Creates a new student with the provided details. University ID and email must be unique."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Student created successfully",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid input or student already exists",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class))),
            @ApiResponse(responseCode = "404", description = "Batch not found",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class)))
    })
    public ResponseEntity<APIResponse<StudentResponseDto>> createStudent(
            @Parameter(description = "Student details to be created", required = true)
            @Valid @RequestBody StudentRequestDto studentRequestDto,
            HttpServletRequest request) {
        
        log.info("StudentController :: createStudent() :: initiating :: {}", studentRequestDto.getName());
        
        StudentResponseDto response = studentService.createStudent(studentRequestDto);
        APIResponse<StudentResponseDto> apiResponse = APIResponse.success(
                response, 
                "Student created successfully", 
                request.getRequestURI()
        );
        
        log.info("StudentController :: createStudent() :: completed :: student with ID: {}", response.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(apiResponse);
    }

    @GetMapping("/{id}")
    @Operation(
            summary = "Get student by ID",
            description = "Retrieves a specific student by their unique identifier"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Student retrieved successfully",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class))),
            @ApiResponse(responseCode = "404", description = "Student not found",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class)))
    })
    public ResponseEntity<APIResponse<StudentResponseDto>> getStudentById(
            @Parameter(description = "Unique identifier of the student", required = true)
            @PathVariable UUID id,
            HttpServletRequest request) {
        
        log.info("StudentController :: getStudentById() :: fetching :: student with ID: {}", id);
        
        StudentResponseDto response = studentService.getStudentById(id);
        APIResponse<StudentResponseDto> apiResponse = APIResponse.success(
                response, 
                "Student retrieved successfully", 
                request.getRequestURI()
        );
        
        log.info("StudentController :: getStudentById() :: completed :: student: {}", response.getName());
        return ResponseEntity.ok(apiResponse);
    }

    @GetMapping
    @Operation(
            summary = "Get all students",
            description = "Retrieves a list of all students in the system"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Students retrieved successfully",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class)))
    })
    public ResponseEntity<APIResponse<List<StudentResponseDto>>> getAllStudents(
            HttpServletRequest request) {
        
        log.info("StudentController :: getAllStudents() :: fetching :: all students");
        
        List<StudentResponseDto> response = studentService.getAllStudents();
        APIResponse<List<StudentResponseDto>> apiResponse = APIResponse.success(
                response, 
                "Students retrieved successfully", 
                request.getRequestURI()
        );
        
        log.info("StudentController :: getAllStudents() :: completed :: {} students found", response.size());
        return ResponseEntity.ok(apiResponse);
    }

    @GetMapping("/batch/{batchId}")
    @Operation(
            summary = "Get students by batch ID",
            description = "Retrieves all students enrolled in a specific batch"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Students retrieved successfully",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class))),
            @ApiResponse(responseCode = "404", description = "Batch not found",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class)))
    })
    public ResponseEntity<APIResponse<List<StudentResponseDto>>> getStudentsByBatchId(
            @Parameter(description = "Batch ID to filter students", required = true)
            @PathVariable UUID batchId,
            HttpServletRequest request) {
        
        log.info("StudentController :: getStudentsByBatchId() :: fetching :: students for batch ID: {}", batchId);
        
        List<StudentResponseDto> response = studentService.getStudentsByBatchId(batchId);
        APIResponse<List<StudentResponseDto>> apiResponse = APIResponse.success(
                response, 
                "Students retrieved successfully", 
                request.getRequestURI()
        );
        
        log.info("StudentController :: getStudentsByBatchId() :: completed :: {} students found for batch", response.size());
        return ResponseEntity.ok(apiResponse);
    }

    @PutMapping("/{id}")
    @Operation(
            summary = "Update an existing student",
            description = "Updates an existing student with the provided details. University ID and email must remain unique."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Student updated successfully",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid input or student already exists",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class))),
            @ApiResponse(responseCode = "404", description = "Student or batch not found",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class)))
    })
    public ResponseEntity<APIResponse<StudentResponseDto>> updateStudent(
            @Parameter(description = "Unique identifier of the student to update", required = true)
            @PathVariable UUID id,
            @Parameter(description = "Updated student details", required = true)
            @Valid @RequestBody StudentRequestDto studentRequestDto,
            HttpServletRequest request) {
        
        log.info("StudentController :: updateStudent() :: updating :: student with ID: {} to name: {}", id, studentRequestDto.getName());
        
        StudentResponseDto response = studentService.updateStudent(id, studentRequestDto);
        APIResponse<StudentResponseDto> apiResponse = APIResponse.success(
                response, 
                "Student updated successfully", 
                request.getRequestURI()
        );
        
        log.info("StudentController :: updateStudent() :: completed :: student: {}", response.getName());
        return ResponseEntity.ok(apiResponse);
    }

    @DeleteMapping("/{id}")
    @Operation(
            summary = "Delete a student",
            description = "Permanently deletes a student from the system. This action cannot be undone."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Student deleted successfully",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class))),
            @ApiResponse(responseCode = "404", description = "Student not found",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class)))
    })
    public ResponseEntity<APIResponse<String>> deleteStudent(
            @Parameter(description = "Unique identifier of the student to delete", required = true)
            @PathVariable UUID id,
            HttpServletRequest request) {
        
        log.info("StudentController :: deleteStudent() :: deleting :: student with ID: {}", id);
        
        studentService.deleteStudent(id);
        APIResponse<String> apiResponse = APIResponse.success(
                null, 
                "Student deleted successfully", 
                request.getRequestURI()
        );
        
        log.info("StudentController :: deleteStudent() :: completed :: student with ID: {} deleted", id);
        return ResponseEntity.ok(apiResponse);
    }
}