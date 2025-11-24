package com.Lamicons.AuthAmsService.controller;

import com.Lamicons.AuthAmsService.dto.APIResponse;
import com.Lamicons.AuthAmsService.dto.request.ResourceRequestDto;
import com.Lamicons.AuthAmsService.dto.response.ResourceResponseDto;
import com.Lamicons.AuthAmsService.service.ResourceService;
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
@RequestMapping("/api/v1/resources")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Resource Management", description = "APIs for managing educational resources and materials")
public class ResourceController {

    private final ResourceService resourceService;

    @PostMapping
    @Operation(
            summary = "Create a new resource",
            description = "Creates a new educational resource with the provided details for a specific batch."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Resource created successfully",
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
    public ResponseEntity<APIResponse<ResourceResponseDto>> createResource(
            @Parameter(description = "Resource details to be created", required = true)
            @Valid @RequestBody ResourceRequestDto resourceRequestDto,
            HttpServletRequest request) {
        
        log.info("ResourceController :: createResource() :: initiating :: resource title: {} for batch ID: {}", 
                resourceRequestDto.getTitle(), resourceRequestDto.getBatchId());
        
        ResourceResponseDto response = resourceService.createResource(resourceRequestDto);
        APIResponse<ResourceResponseDto> apiResponse = APIResponse.success(
                response, 
                "Resource created successfully", 
                request.getRequestURI()
        );
        
        log.info("ResourceController :: createResource() :: completed :: resource with ID: {}", response.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(apiResponse);
    }

    @GetMapping("/{id}")
    @Operation(
            summary = "Get resource by ID",
            description = "Retrieves a specific resource by its unique identifier"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Resource retrieved successfully",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class))),
            @ApiResponse(responseCode = "404", description = "Resource not found",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class)))
    })
    public ResponseEntity<APIResponse<ResourceResponseDto>> getResourceById(
            @Parameter(description = "Unique identifier of the resource", required = true)
            @PathVariable UUID id,
            HttpServletRequest request) {
        
        log.info("ResourceController :: getResourceById() :: fetching :: resource with ID: {}", id);
        
        ResourceResponseDto response = resourceService.getResourceById(id);
        APIResponse<ResourceResponseDto> apiResponse = APIResponse.success(
                response, 
                "Resource retrieved successfully", 
                request.getRequestURI()
        );
        
        log.info("ResourceController :: getResourceById() :: completed :: resource: {}", response.getTitle());
        return ResponseEntity.ok(apiResponse);
    }

    @GetMapping
    @Operation(
            summary = "Get all resources",
            description = "Retrieves a list of all resources in the system"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Resources retrieved successfully",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class)))
    })
    public ResponseEntity<APIResponse<List<ResourceResponseDto>>> getAllResources(
            HttpServletRequest request) {
        
        log.info("ResourceController :: getAllResources() :: fetching :: all resources");
        
        List<ResourceResponseDto> response = resourceService.getAllResources();
        APIResponse<List<ResourceResponseDto>> apiResponse = APIResponse.success(
                response, 
                "Resources retrieved successfully", 
                request.getRequestURI()
        );
        
        log.info("ResourceController :: getAllResources() :: completed :: {} resources found", response.size());
        return ResponseEntity.ok(apiResponse);
    }

    @GetMapping("/batch/{batchId}")
    @Operation(
            summary = "Get resources by batch ID",
            description = "Retrieves all resources for a specific batch"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Resources retrieved successfully",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class))),
            @ApiResponse(responseCode = "404", description = "Batch not found",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class)))
    })
    public ResponseEntity<APIResponse<List<ResourceResponseDto>>> getResourcesByBatchId(
            @Parameter(description = "Batch ID to filter resources", required = true)
            @PathVariable UUID batchId,
            HttpServletRequest request) {
        
        log.info("ResourceController :: getResourcesByBatchId() :: fetching :: resources for batch ID: {}", batchId);
        
        List<ResourceResponseDto> response = resourceService.getResourcesByBatchId(batchId);
        APIResponse<List<ResourceResponseDto>> apiResponse = APIResponse.success(
                response, 
                "Resources retrieved successfully", 
                request.getRequestURI()
        );
        
        log.info("ResourceController :: getResourcesByBatchId() :: completed :: {} resources found for batch", response.size());
        return ResponseEntity.ok(apiResponse);
    }

    @PutMapping("/{id}")
    @Operation(
            summary = "Update an existing resource",
            description = "Updates an existing resource with the provided details."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Resource updated successfully",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid input data",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class))),
            @ApiResponse(responseCode = "404", description = "Resource or batch not found",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class)))
    })
    public ResponseEntity<APIResponse<ResourceResponseDto>> updateResource(
            @Parameter(description = "Unique identifier of the resource to update", required = true)
            @PathVariable UUID id,
            @Parameter(description = "Updated resource details", required = true)
            @Valid @RequestBody ResourceRequestDto resourceRequestDto,
            HttpServletRequest request) {
        
        log.info("ResourceController :: updateResource() :: updating :: resource with ID: {} to title: {}", id, resourceRequestDto.getTitle());
        
        ResourceResponseDto response = resourceService.updateResource(id, resourceRequestDto);
        APIResponse<ResourceResponseDto> apiResponse = APIResponse.success(
                response, 
                "Resource updated successfully", 
                request.getRequestURI()
        );
        
        log.info("ResourceController :: updateResource() :: completed :: resource: {}", response.getTitle());
        return ResponseEntity.ok(apiResponse);
    }

    @DeleteMapping("/{id}")
    @Operation(
            summary = "Delete a resource",
            description = "Permanently deletes a resource from the system. This action cannot be undone."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Resource deleted successfully",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class))),
            @ApiResponse(responseCode = "404", description = "Resource not found",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class)))
    })
    public ResponseEntity<APIResponse<String>> deleteResource(
            @Parameter(description = "Unique identifier of the resource to delete", required = true)
            @PathVariable UUID id,
            HttpServletRequest request) {
        
        log.info("ResourceController :: deleteResource() :: deleting :: resource with ID: {}", id);
        
        resourceService.deleteResource(id);
        APIResponse<String> apiResponse = APIResponse.success(
                null, 
                "Resource deleted successfully", 
                request.getRequestURI()
        );
        
        log.info("ResourceController :: deleteResource() :: completed :: resource with ID: {} deleted", id);
        return ResponseEntity.ok(apiResponse);
    }
}