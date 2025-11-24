package com.Lamicons.AuthAmsService.controller;

import com.Lamicons.AuthAmsService.dto.APIResponse;
import com.Lamicons.AuthAmsService.dto.request.StudentAssessmentRequestDto;
import com.Lamicons.AuthAmsService.dto.response.StudentAssessmentResponseDto;
import com.Lamicons.AuthAmsService.service.StudentAssessmentService;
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
@RequestMapping("/api/v1/student-assessments")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Student Assessment Management", description = "APIs for managing student assessment scores and results")
public class StudentAssessmentController {

    private final StudentAssessmentService studentAssessmentService;

    @PostMapping
    @Operation(
            summary = "Create a new student assessment",
            description = "Records assessment results for a specific student. Each student can only have one assessment record per assessment."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Student assessment created successfully",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid input or student assessment already exists",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class))),
            @ApiResponse(responseCode = "404", description = "Student or assessment not found",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class)))
    })
    public ResponseEntity<APIResponse<StudentAssessmentResponseDto>> createStudentAssessment(
            @Parameter(description = "Student assessment details to be created", required = true)
            @Valid @RequestBody StudentAssessmentRequestDto studentAssessmentRequestDto,
            HttpServletRequest request) {
        
        log.info("StudentAssessmentController :: createStudentAssessment() :: initiating :: student ID: {} for assessment ID: {}", 
                studentAssessmentRequestDto.getStudentId(), studentAssessmentRequestDto.getAssessmentId());
        
        StudentAssessmentResponseDto response = studentAssessmentService.createStudentAssessment(studentAssessmentRequestDto);
        APIResponse<StudentAssessmentResponseDto> apiResponse = APIResponse.success(
                response, 
                "Student assessment created successfully", 
                request.getRequestURI()
        );
        
        log.info("StudentAssessmentController :: createStudentAssessment() :: completed :: student assessment with ID: {}", response.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(apiResponse);
    }

    @GetMapping("/{id}")
    @Operation(
            summary = "Get student assessment by ID",
            description = "Retrieves a specific student assessment by its unique identifier"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Student assessment retrieved successfully",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class))),
            @ApiResponse(responseCode = "404", description = "Student assessment not found",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class)))
    })
    public ResponseEntity<APIResponse<StudentAssessmentResponseDto>> getStudentAssessmentById(
            @Parameter(description = "Unique identifier of the student assessment", required = true)
            @PathVariable UUID id,
            HttpServletRequest request) {
        
        log.info("StudentAssessmentController :: getStudentAssessmentById() :: fetching :: student assessment with ID: {}", id);
        
        StudentAssessmentResponseDto response = studentAssessmentService.getStudentAssessmentById(id);
        APIResponse<StudentAssessmentResponseDto> apiResponse = APIResponse.success(
                response, 
                "Student assessment retrieved successfully", 
                request.getRequestURI()
        );
        
        log.info("StudentAssessmentController :: getStudentAssessmentById() :: completed :: student assessment found");
        return ResponseEntity.ok(apiResponse);
    }

    @GetMapping
    @Operation(
            summary = "Get all student assessments",
            description = "Retrieves a list of all student assessments in the system"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Student assessments retrieved successfully",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class)))
    })
    public ResponseEntity<APIResponse<List<StudentAssessmentResponseDto>>> getAllStudentAssessments(
            HttpServletRequest request) {
        
        log.info("StudentAssessmentController :: getAllStudentAssessments() :: fetching :: all student assessments");
        
        List<StudentAssessmentResponseDto> response = studentAssessmentService.getAllStudentAssessments();
        APIResponse<List<StudentAssessmentResponseDto>> apiResponse = APIResponse.success(
                response, 
                "Student assessments retrieved successfully", 
                request.getRequestURI()
        );
        
        log.info("StudentAssessmentController :: getAllStudentAssessments() :: completed :: {} student assessments found", response.size());
        return ResponseEntity.ok(apiResponse);
    }

    @GetMapping("/student/{studentId}")
    @Operation(
            summary = "Get student assessments by student ID",
            description = "Retrieves all assessment results for a specific student, ordered by assessment date"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Student assessments retrieved successfully",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class))),
            @ApiResponse(responseCode = "404", description = "Student not found",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class)))
    })
    public ResponseEntity<APIResponse<List<StudentAssessmentResponseDto>>> getStudentAssessmentsByStudentId(
            @Parameter(description = "Student ID to filter assessments", required = true)
            @PathVariable UUID studentId,
            HttpServletRequest request) {
        
        log.info("StudentAssessmentController :: getStudentAssessmentsByStudentId() :: fetching :: assessments for student ID: {}", studentId);
        
        List<StudentAssessmentResponseDto> response = studentAssessmentService.getStudentAssessmentsByStudentId(studentId);
        APIResponse<List<StudentAssessmentResponseDto>> apiResponse = APIResponse.success(
                response, 
                "Student assessments retrieved successfully", 
                request.getRequestURI()
        );
        
        log.info("StudentAssessmentController :: getStudentAssessmentsByStudentId() :: completed :: {} assessments found for student", response.size());
        return ResponseEntity.ok(apiResponse);
    }

    @GetMapping("/assessment/{assessmentId}")
    @Operation(
            summary = "Get student assessments by assessment ID",
            description = "Retrieves all student results for a specific assessment"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Student assessments retrieved successfully",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class))),
            @ApiResponse(responseCode = "404", description = "Assessment not found",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class)))
    })
    public ResponseEntity<APIResponse<List<StudentAssessmentResponseDto>>> getStudentAssessmentsByAssessmentId(
            @Parameter(description = "Assessment ID to filter student results", required = true)
            @PathVariable UUID assessmentId,
            HttpServletRequest request) {
        
        log.info("StudentAssessmentController :: getStudentAssessmentsByAssessmentId() :: fetching :: student results for assessment ID: {}", assessmentId);
        
        List<StudentAssessmentResponseDto> response = studentAssessmentService.getStudentAssessmentsByAssessmentId(assessmentId);
        APIResponse<List<StudentAssessmentResponseDto>> apiResponse = APIResponse.success(
                response, 
                "Student assessments retrieved successfully", 
                request.getRequestURI()
        );
        
        log.info("StudentAssessmentController :: getStudentAssessmentsByAssessmentId() :: completed :: {} student results found for assessment", response.size());
        return ResponseEntity.ok(apiResponse);
    }

    @PutMapping("/{id}")
    @Operation(
            summary = "Update an existing student assessment",
            description = "Updates an existing student assessment with the provided details."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Student assessment updated successfully",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid input or student assessment already exists",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class))),
            @ApiResponse(responseCode = "404", description = "Student assessment, student, or assessment not found",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class)))
    })
    public ResponseEntity<APIResponse<StudentAssessmentResponseDto>> updateStudentAssessment(
            @Parameter(description = "Unique identifier of the student assessment to update", required = true)
            @PathVariable UUID id,
            @Parameter(description = "Updated student assessment details", required = true)
            @Valid @RequestBody StudentAssessmentRequestDto studentAssessmentRequestDto,
            HttpServletRequest request) {
        
        log.info("StudentAssessmentController :: updateStudentAssessment() :: updating :: student assessment with ID: {}", id);
        
        StudentAssessmentResponseDto response = studentAssessmentService.updateStudentAssessment(id, studentAssessmentRequestDto);
        APIResponse<StudentAssessmentResponseDto> apiResponse = APIResponse.success(
                response, 
                "Student assessment updated successfully", 
                request.getRequestURI()
        );
        
        log.info("StudentAssessmentController :: updateStudentAssessment() :: completed :: student assessment updated");
        return ResponseEntity.ok(apiResponse);
    }

    @DeleteMapping("/{id}")
    @Operation(
            summary = "Delete a student assessment",
            description = "Permanently deletes a student assessment from the system. This action cannot be undone."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Student assessment deleted successfully",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class))),
            @ApiResponse(responseCode = "404", description = "Student assessment not found",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class)))
    })
    public ResponseEntity<APIResponse<String>> deleteStudentAssessment(
            @Parameter(description = "Unique identifier of the student assessment to delete", required = true)
            @PathVariable UUID id,
            HttpServletRequest request) {
        
        log.info("StudentAssessmentController :: deleteStudentAssessment() :: deleting :: student assessment with ID: {}", id);
        
        studentAssessmentService.deleteStudentAssessment(id);
        APIResponse<String> apiResponse = APIResponse.success(
                null, 
                "Student assessment deleted successfully", 
                request.getRequestURI()
        );
        
        log.info("StudentAssessmentController :: deleteStudentAssessment() :: completed :: student assessment with ID: {} deleted", id);
        return ResponseEntity.ok(apiResponse);
    }
}