package com.Lamicons.AuthAmsService.controller;

import com.Lamicons.AuthAmsService.dto.APIResponse;
import com.Lamicons.AuthAmsService.dto.request.BatchRequestDto;
import com.Lamicons.AuthAmsService.dto.response.BatchResponseDto;
import com.Lamicons.AuthAmsService.service.BatchService;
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
@RequestMapping("/api/v1/batches")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Batch Management", description = "APIs for managing batches in the education system")
public class BatchController {

    private final BatchService batchService;

    @PostMapping
    @Operation(
            summary = "Create a new batch",
            description = "Creates a new batch with the provided details. Batch name must be unique and course must exist."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Batch created successfully",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid input or batch name already exists",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class))),
            @ApiResponse(responseCode = "404", description = "Course not found",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class)))
    })
    public ResponseEntity<APIResponse<BatchResponseDto>> createBatch(
            @Parameter(description = "Batch details to be created", required = true)
            @Valid @RequestBody BatchRequestDto batchRequestDto,
            HttpServletRequest request) {
        
        log.info("BatchController :: createBatch() :: initiating :: {}", batchRequestDto.getBatchName());
        
        BatchResponseDto response = batchService.createBatch(batchRequestDto);
        APIResponse<BatchResponseDto> apiResponse = APIResponse.success(
                response, 
                "Batch created successfully", 
                request.getRequestURI()
        );
        
        log.info("BatchController :: createBatch() :: completed :: batch with ID: {}", response.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(apiResponse);
    }

    @GetMapping("/{id}")
    @Operation(
            summary = "Get batch by ID",
            description = "Retrieves a specific batch by its unique identifier"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Batch retrieved successfully",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class))),
            @ApiResponse(responseCode = "404", description = "Batch not found",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class)))
    })
    public ResponseEntity<APIResponse<BatchResponseDto>> getBatchById(
            @Parameter(description = "Unique identifier of the batch", required = true)
            @PathVariable UUID id,
            HttpServletRequest request) {
        
        log.info("BatchController :: getBatchById() :: fetching :: batch with ID: {}", id);
        
        BatchResponseDto response = batchService.getBatchById(id);
        APIResponse<BatchResponseDto> apiResponse = APIResponse.success(
                response, 
                "Batch retrieved successfully", 
                request.getRequestURI()
        );
        
        log.info("BatchController :: getBatchById() :: completed :: batch: {}", response.getBatchName());
        return ResponseEntity.ok(apiResponse);
    }

    @GetMapping
    @Operation(
            summary = "Get all batches",
            description = "Retrieves a list of all batches in the system"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Batches retrieved successfully",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class)))
    })
    public ResponseEntity<APIResponse<List<BatchResponseDto>>> getAllBatches(
            HttpServletRequest request) {
        
        log.info("BatchController :: getAllBatches() :: fetching :: all batches");
        
        List<BatchResponseDto> response = batchService.getAllBatches();
        APIResponse<List<BatchResponseDto>> apiResponse = APIResponse.success(
                response, 
                "Batches retrieved successfully", 
                request.getRequestURI()
        );
        
        log.info("BatchController :: getAllBatches() :: completed :: {} batches found", response.size());
        return ResponseEntity.ok(apiResponse);
    }

    @GetMapping("/course/{courseId}")
    @Operation(
            summary = "Get batches by course ID",
            description = "Retrieves all batches for a specific course"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Batches retrieved successfully",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class))),
            @ApiResponse(responseCode = "404", description = "Course not found",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class)))
    })
    public ResponseEntity<APIResponse<List<BatchResponseDto>>> getBatchesByCourseId(
            @Parameter(description = "Course ID to filter batches", required = true)
            @PathVariable UUID courseId,
            HttpServletRequest request) {
        
        log.info("BatchController :: getBatchesByCourseId() :: fetching :: batches for course ID: {}", courseId);
        
        List<BatchResponseDto> response = batchService.getBatchesByCourseId(courseId);
        APIResponse<List<BatchResponseDto>> apiResponse = APIResponse.success(
                response, 
                "Batches retrieved successfully", 
                request.getRequestURI()
        );
        
        log.info("BatchController :: getBatchesByCourseId() :: completed :: {} batches found for course", response.size());
        return ResponseEntity.ok(apiResponse);
    }

    @PutMapping("/{id}")
    @Operation(
            summary = "Update an existing batch",
            description = "Updates an existing batch with the provided details. Batch name must remain unique."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Batch updated successfully",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid input or batch name already exists",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class))),
            @ApiResponse(responseCode = "404", description = "Batch or course not found",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class)))
    })
    public ResponseEntity<APIResponse<BatchResponseDto>> updateBatch(
            @Parameter(description = "Unique identifier of the batch to update", required = true)
            @PathVariable UUID id,
            @Parameter(description = "Updated batch details", required = true)
            @Valid @RequestBody BatchRequestDto batchRequestDto,
            HttpServletRequest request) {
        
        log.info("BatchController :: updateBatch() :: updating :: batch with ID: {} to name: {}", id, batchRequestDto.getBatchName());
        
        BatchResponseDto response = batchService.updateBatch(id, batchRequestDto);
        APIResponse<BatchResponseDto> apiResponse = APIResponse.success(
                response, 
                "Batch updated successfully", 
                request.getRequestURI()
        );
        
        log.info("BatchController :: updateBatch() :: completed :: batch: {}", response.getBatchName());
        return ResponseEntity.ok(apiResponse);
    }

    @DeleteMapping("/{id}")
    @Operation(
            summary = "Delete a batch",
            description = "Permanently deletes a batch from the system. This action cannot be undone."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Batch deleted successfully",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class))),
            @ApiResponse(responseCode = "404", description = "Batch not found",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class)))
    })
    public ResponseEntity<APIResponse<String>> deleteBatch(
            @Parameter(description = "Unique identifier of the batch to delete", required = true)
            @PathVariable UUID id,
            HttpServletRequest request) {
        
        log.info("BatchController :: deleteBatch() :: deleting :: batch with ID: {}", id);
        
        batchService.deleteBatch(id);
        APIResponse<String> apiResponse = APIResponse.success(
                null, 
                "Batch deleted successfully", 
                request.getRequestURI()
        );
        
        log.info("BatchController :: deleteBatch() :: completed :: batch with ID: {} deleted", id);
        return ResponseEntity.ok(apiResponse);
    }
}