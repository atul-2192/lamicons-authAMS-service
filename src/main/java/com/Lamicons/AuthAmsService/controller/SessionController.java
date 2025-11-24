package com.Lamicons.AuthAmsService.controller;

import com.Lamicons.AuthAmsService.dto.APIResponse;
import com.Lamicons.AuthAmsService.dto.request.SessionRequestDto;
import com.Lamicons.AuthAmsService.dto.response.SessionResponseDto;
import com.Lamicons.AuthAmsService.service.SessionService;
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
@RequestMapping("/api/v1/sessions")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Session Management", description = "APIs for managing training sessions in the education system")
public class SessionController {

    private final SessionService sessionService;

    @PostMapping
    @Operation(
            summary = "Create a new session",
            description = "Creates a new training session with the provided details for a specific batch."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Session created successfully",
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
    public ResponseEntity<APIResponse<SessionResponseDto>> createSession(
            @Parameter(description = "Session details to be created", required = true)
            @Valid @RequestBody SessionRequestDto sessionRequestDto,
            HttpServletRequest request) {
        
        log.info("SessionController :: createSession() :: initiating :: session topic: {} for batch ID: {}", 
                sessionRequestDto.getTopic(), sessionRequestDto.getBatchId());
        
        SessionResponseDto response = sessionService.createSession(sessionRequestDto);
        APIResponse<SessionResponseDto> apiResponse = APIResponse.success(
                response, 
                "Session created successfully", 
                request.getRequestURI()
        );
        
        log.info("SessionController :: createSession() :: completed :: session with ID: {}", response.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(apiResponse);
    }

    @GetMapping("/{id}")
    @Operation(
            summary = "Get session by ID",
            description = "Retrieves a specific session by its unique identifier"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Session retrieved successfully",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class))),
            @ApiResponse(responseCode = "404", description = "Session not found",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class)))
    })
    public ResponseEntity<APIResponse<SessionResponseDto>> getSessionById(
            @Parameter(description = "Unique identifier of the session", required = true)
            @PathVariable UUID id,
            HttpServletRequest request) {
        
        log.info("SessionController :: getSessionById() :: fetching :: session with ID: {}", id);
        
        SessionResponseDto response = sessionService.getSessionById(id);
        APIResponse<SessionResponseDto> apiResponse = APIResponse.success(
                response, 
                "Session retrieved successfully", 
                request.getRequestURI()
        );
        
        log.info("SessionController :: getSessionById() :: completed :: session: {}", response.getTopic());
        return ResponseEntity.ok(apiResponse);
    }

    @GetMapping
    @Operation(
            summary = "Get all sessions",
            description = "Retrieves a list of all sessions in the system"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Sessions retrieved successfully",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class)))
    })
    public ResponseEntity<APIResponse<List<SessionResponseDto>>> getAllSessions(
            HttpServletRequest request) {
        
        log.info("SessionController :: getAllSessions() :: fetching :: all sessions");
        
        List<SessionResponseDto> response = sessionService.getAllSessions();
        APIResponse<List<SessionResponseDto>> apiResponse = APIResponse.success(
                response, 
                "Sessions retrieved successfully", 
                request.getRequestURI()
        );
        
        log.info("SessionController :: getAllSessions() :: completed :: {} sessions found", response.size());
        return ResponseEntity.ok(apiResponse);
    }

    @GetMapping("/batch/{batchId}")
    @Operation(
            summary = "Get sessions by batch ID",
            description = "Retrieves all sessions for a specific batch, ordered by session date"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Sessions retrieved successfully",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class))),
            @ApiResponse(responseCode = "404", description = "Batch not found",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class)))
    })
    public ResponseEntity<APIResponse<List<SessionResponseDto>>> getSessionsByBatchId(
            @Parameter(description = "Batch ID to filter sessions", required = true)
            @PathVariable UUID batchId,
            HttpServletRequest request) {
        
        log.info("SessionController :: getSessionsByBatchId() :: fetching :: sessions for batch ID: {}", batchId);
        
        List<SessionResponseDto> response = sessionService.getSessionsByBatchId(batchId);
        APIResponse<List<SessionResponseDto>> apiResponse = APIResponse.success(
                response, 
                "Sessions retrieved successfully", 
                request.getRequestURI()
        );
        
        log.info("SessionController :: getSessionsByBatchId() :: completed :: {} sessions found for batch", response.size());
        return ResponseEntity.ok(apiResponse);
    }

    @PutMapping("/{id}")
    @Operation(
            summary = "Update an existing session",
            description = "Updates an existing session with the provided details."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Session updated successfully",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid input data",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class))),
            @ApiResponse(responseCode = "404", description = "Session or batch not found",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class)))
    })
    public ResponseEntity<APIResponse<SessionResponseDto>> updateSession(
            @Parameter(description = "Unique identifier of the session to update", required = true)
            @PathVariable UUID id,
            @Parameter(description = "Updated session details", required = true)
            @Valid @RequestBody SessionRequestDto sessionRequestDto,
            HttpServletRequest request) {
        
        log.info("SessionController :: updateSession() :: updating :: session with ID: {} to topic: {}", id, sessionRequestDto.getTopic());
        
        SessionResponseDto response = sessionService.updateSession(id, sessionRequestDto);
        APIResponse<SessionResponseDto> apiResponse = APIResponse.success(
                response, 
                "Session updated successfully", 
                request.getRequestURI()
        );
        
        log.info("SessionController :: updateSession() :: completed :: session: {}", response.getTopic());
        return ResponseEntity.ok(apiResponse);
    }

    @DeleteMapping("/{id}")
    @Operation(
            summary = "Delete a session",
            description = "Permanently deletes a session from the system. This action cannot be undone."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Session deleted successfully",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class))),
            @ApiResponse(responseCode = "404", description = "Session not found",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class)))
    })
    public ResponseEntity<APIResponse<String>> deleteSession(
            @Parameter(description = "Unique identifier of the session to delete", required = true)
            @PathVariable UUID id,
            HttpServletRequest request) {
        
        log.info("SessionController :: deleteSession() :: deleting :: session with ID: {}", id);
        
        sessionService.deleteSession(id);
        APIResponse<String> apiResponse = APIResponse.success(
                null, 
                "Session deleted successfully", 
                request.getRequestURI()
        );
        
        log.info("SessionController :: deleteSession() :: completed :: session with ID: {} deleted", id);
        return ResponseEntity.ok(apiResponse);
    }
}