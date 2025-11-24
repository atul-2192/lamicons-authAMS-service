package com.Lamicons.AuthAmsService.controller;

import com.Lamicons.AuthAmsService.dto.APIResponse;
import com.Lamicons.AuthAmsService.dto.request.AssessmentRequestDto;
import com.Lamicons.AuthAmsService.dto.response.AssessmentResponseDto;
import com.Lamicons.AuthAmsService.service.AssessmentService;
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
@RequestMapping("/api/v1/assessments")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Assessment Management", description = "APIs for managing assessments in the education system")
public class AssessmentController {

    private final AssessmentService assessmentService;

    @PostMapping
    @Operation(
            summary = "Create a new assessment",
            description = "Creates a new assessment with the provided details for a specific batch."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Assessment created successfully",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid input data",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class))),
            @ApiResponse(responseCode = "404", description = "Batch not found",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class)))
    })
    public ResponseEntity<APIResponse<AssessmentResponseDto>> createAssessment(
            @Parameter(description = "Assessment details to be created", required = true)
            @Valid @RequestBody AssessmentRequestDto assessmentRequestDto,
            HttpServletRequest request) {
        
        log.info("AssessmentController :: createAssessment() :: initiating :: {}", assessmentRequestDto.getTitle());
        
        AssessmentResponseDto response = assessmentService.createAssessment(assessmentRequestDto);
        APIResponse<AssessmentResponseDto> apiResponse = APIResponse.success(
                response, 
                "Assessment created successfully", 
                request.getRequestURI()
        );
        
        log.info("AssessmentController :: createAssessment() :: completed :: assessment with ID: {}", response.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(apiResponse);
    }

    @GetMapping("/{id}")
    @Operation(
            summary = "Get assessment by ID",
            description = "Retrieves a specific assessment by its unique identifier"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Assessment retrieved successfully",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class))),
            @ApiResponse(responseCode = "404", description = "Assessment not found",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class)))
    })
    public ResponseEntity<APIResponse<AssessmentResponseDto>> getAssessmentById(
            @Parameter(description = "Unique identifier of the assessment", required = true)
            @PathVariable UUID id,
            HttpServletRequest request) {
        
        log.info("AssessmentController :: getAssessmentById() :: fetching :: assessment with ID: {}", id);
        
        AssessmentResponseDto response = assessmentService.getAssessmentById(id);
        APIResponse<AssessmentResponseDto> apiResponse = APIResponse.success(
                response, 
                "Assessment retrieved successfully", 
                request.getRequestURI()
        );
        
        log.info("AssessmentController :: getAssessmentById() :: completed :: assessment: {}", response.getTitle());
        return ResponseEntity.ok(apiResponse);
    }

    @GetMapping
    @Operation(
            summary = "Get all assessments",
            description = "Retrieves a list of all assessments in the system"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Assessments retrieved successfully",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class)))
    })
    public ResponseEntity<APIResponse<List<AssessmentResponseDto>>> getAllAssessments(
            HttpServletRequest request) {
        
        log.info("AssessmentController :: getAllAssessments() :: fetching :: all assessments");
        
        List<AssessmentResponseDto> response = assessmentService.getAllAssessments();
        APIResponse<List<AssessmentResponseDto>> apiResponse = APIResponse.success(
                response, 
                "Assessments retrieved successfully", 
                request.getRequestURI()
        );
        
        log.info("AssessmentController :: getAllAssessments() :: completed :: {} assessments found", response.size());
        return ResponseEntity.ok(apiResponse);
    }

    @GetMapping("/batch/{batchId}")
    @Operation(
            summary = "Get assessments by batch ID",
            description = "Retrieves all assessments for a specific batch, ordered by date"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Assessments retrieved successfully",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class))),
            @ApiResponse(responseCode = "404", description = "Batch not found",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class)))
    })
    public ResponseEntity<APIResponse<List<AssessmentResponseDto>>> getAssessmentsByBatchId(
            @Parameter(description = "Batch ID to filter assessments", required = true)
            @PathVariable UUID batchId,
            HttpServletRequest request) {
        
        log.info("AssessmentController :: getAssessmentsByBatchId() :: fetching :: assessments for batch ID: {}", batchId);
        
        List<AssessmentResponseDto> response = assessmentService.getAssessmentsByBatchId(batchId);
        APIResponse<List<AssessmentResponseDto>> apiResponse = APIResponse.success(
                response, 
                "Assessments retrieved successfully", 
                request.getRequestURI()
        );
        
        log.info("AssessmentController :: getAssessmentsByBatchId() :: completed :: {} assessments found for batch", response.size());
        return ResponseEntity.ok(apiResponse);
    }

    @PutMapping("/{id}")
    @Operation(
            summary = "Update an existing assessment",
            description = "Updates an existing assessment with the provided details."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Assessment updated successfully",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid input data",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class))),
            @ApiResponse(responseCode = "404", description = "Assessment or batch not found",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class)))
    })
    public ResponseEntity<APIResponse<AssessmentResponseDto>> updateAssessment(
            @Parameter(description = "Unique identifier of the assessment to update", required = true)
            @PathVariable UUID id,
            @Parameter(description = "Updated assessment details", required = true)
            @Valid @RequestBody AssessmentRequestDto assessmentRequestDto,
            HttpServletRequest request) {
        
        log.info("AssessmentController :: updateAssessment() :: updating :: assessment with ID: {} to title: {}", id, assessmentRequestDto.getTitle());
        
        AssessmentResponseDto response = assessmentService.updateAssessment(id, assessmentRequestDto);
        APIResponse<AssessmentResponseDto> apiResponse = APIResponse.success(
                response, 
                "Assessment updated successfully", 
                request.getRequestURI()
        );
        
        log.info("AssessmentController :: updateAssessment() :: completed :: assessment: {}", response.getTitle());
        return ResponseEntity.ok(apiResponse);
    }

    @DeleteMapping("/{id}")
    @Operation(
            summary = "Delete an assessment",
            description = "Permanently deletes an assessment from the system. This action cannot be undone."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Assessment deleted successfully",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class))),
            @ApiResponse(responseCode = "404", description = "Assessment not found",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class)))
    })
    public ResponseEntity<APIResponse<String>> deleteAssessment(
            @Parameter(description = "Unique identifier of the assessment to delete", required = true)
            @PathVariable UUID id,
            HttpServletRequest request) {
        
        log.info("AssessmentController :: deleteAssessment() :: deleting :: assessment with ID: {}", id);
        
        assessmentService.deleteAssessment(id);
        APIResponse<String> apiResponse = APIResponse.success(
                null, 
                "Assessment deleted successfully", 
                request.getRequestURI()
        );
        
        log.info("AssessmentController :: deleteAssessment() :: completed :: assessment with ID: {} deleted", id);
        return ResponseEntity.ok(apiResponse);
    }
}