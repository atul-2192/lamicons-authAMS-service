package com.Lamicons.AuthAmsService.controller;

import com.Lamicons.AuthAmsService.dto.APIResponse;
import com.Lamicons.AuthAmsService.dto.request.AttendanceRequestDto;
import com.Lamicons.AuthAmsService.dto.response.AttendanceResponseDto;
import com.Lamicons.AuthAmsService.service.AttendanceService;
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
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/attendance")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Attendance Management", description = "APIs for managing student attendance records")
public class AttendanceController {

    private final AttendanceService attendanceService;

    @PostMapping
    @Operation(
            summary = "Create a new attendance record",
            description = "Records attendance for a specific student in a batch on a particular date. Each student can only have one attendance record per batch per day."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Attendance record created successfully",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid input or attendance already recorded",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class))),
            @ApiResponse(responseCode = "404", description = "Student or batch not found",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class)))
    })
    public ResponseEntity<APIResponse<AttendanceResponseDto>> createAttendance(
            @Parameter(description = "Attendance details to be created", required = true)
            @Valid @RequestBody AttendanceRequestDto attendanceRequestDto,
            HttpServletRequest request) {
        
        log.info("AttendanceController :: createAttendance() :: initiating :: student ID: {} for batch ID: {} on date: {}", 
                attendanceRequestDto.getStudentId(), attendanceRequestDto.getBatchId(), attendanceRequestDto.getDate());
        
        AttendanceResponseDto response = attendanceService.createAttendance(attendanceRequestDto);
        APIResponse<AttendanceResponseDto> apiResponse = APIResponse.success(
                response, 
                "Attendance record created successfully", 
                request.getRequestURI()
        );
        
        log.info("AttendanceController :: createAttendance() :: completed :: attendance with ID: {}", response.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(apiResponse);
    }

    @GetMapping("/{id}")
    @Operation(
            summary = "Get attendance record by ID",
            description = "Retrieves a specific attendance record by its unique identifier"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Attendance record retrieved successfully",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class))),
            @ApiResponse(responseCode = "404", description = "Attendance record not found",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class)))
    })
    public ResponseEntity<APIResponse<AttendanceResponseDto>> getAttendanceById(
            @Parameter(description = "Unique identifier of the attendance record", required = true)
            @PathVariable UUID id,
            HttpServletRequest request) {
        
        log.info("AttendanceController :: getAttendanceById() :: fetching :: attendance with ID: {}", id);
        
        AttendanceResponseDto response = attendanceService.getAttendanceById(id);
        APIResponse<AttendanceResponseDto> apiResponse = APIResponse.success(
                response, 
                "Attendance record retrieved successfully", 
                request.getRequestURI()
        );
        
        log.info("AttendanceController :: getAttendanceById() :: completed :: attendance found");
        return ResponseEntity.ok(apiResponse);
    }

    @GetMapping
    @Operation(
            summary = "Get all attendance records",
            description = "Retrieves a list of all attendance records in the system"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Attendance records retrieved successfully",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class)))
    })
    public ResponseEntity<APIResponse<List<AttendanceResponseDto>>> getAllAttendance(
            HttpServletRequest request) {
        
        log.info("AttendanceController :: getAllAttendance() :: fetching :: all attendance records");
        
        List<AttendanceResponseDto> response = attendanceService.getAllAttendance();
        APIResponse<List<AttendanceResponseDto>> apiResponse = APIResponse.success(
                response, 
                "Attendance records retrieved successfully", 
                request.getRequestURI()
        );
        
        log.info("AttendanceController :: getAllAttendance() :: completed :: {} attendance records found", response.size());
        return ResponseEntity.ok(apiResponse);
    }

    @GetMapping("/student/{studentId}")
    @Operation(
            summary = "Get attendance records by student ID",
            description = "Retrieves all attendance records for a specific student, ordered by date (most recent first)"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Attendance records retrieved successfully",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class))),
            @ApiResponse(responseCode = "404", description = "Student not found",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class)))
    })
    public ResponseEntity<APIResponse<List<AttendanceResponseDto>>> getAttendanceByStudentId(
            @Parameter(description = "Student ID to filter attendance records", required = true)
            @PathVariable UUID studentId,
            HttpServletRequest request) {
        
        log.info("AttendanceController :: getAttendanceByStudentId() :: fetching :: attendance for student ID: {}", studentId);
        
        List<AttendanceResponseDto> response = attendanceService.getAttendanceByStudentId(studentId);
        APIResponse<List<AttendanceResponseDto>> apiResponse = APIResponse.success(
                response, 
                "Attendance records retrieved successfully", 
                request.getRequestURI()
        );
        
        log.info("AttendanceController :: getAttendanceByStudentId() :: completed :: {} attendance records found for student", response.size());
        return ResponseEntity.ok(apiResponse);
    }

    @GetMapping("/batch/{batchId}")
    @Operation(
            summary = "Get attendance records by batch ID",
            description = "Retrieves all attendance records for a specific batch"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Attendance records retrieved successfully",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class))),
            @ApiResponse(responseCode = "404", description = "Batch not found",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class)))
    })
    public ResponseEntity<APIResponse<List<AttendanceResponseDto>>> getAttendanceByBatchId(
            @Parameter(description = "Batch ID to filter attendance records", required = true)
            @PathVariable UUID batchId,
            HttpServletRequest request) {
        
        log.info("AttendanceController :: getAttendanceByBatchId() :: fetching :: attendance for batch ID: {}", batchId);
        
        List<AttendanceResponseDto> response = attendanceService.getAttendanceByBatchId(batchId);
        APIResponse<List<AttendanceResponseDto>> apiResponse = APIResponse.success(
                response, 
                "Attendance records retrieved successfully", 
                request.getRequestURI()
        );
        
        log.info("AttendanceController :: getAttendanceByBatchId() :: completed :: {} attendance records found for batch", response.size());
        return ResponseEntity.ok(apiResponse);
    }

    @GetMapping("/date/{date}")
    @Operation(
            summary = "Get attendance records by date",
            description = "Retrieves all attendance records for a specific date across all batches"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Attendance records retrieved successfully",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class)))
    })
    public ResponseEntity<APIResponse<List<AttendanceResponseDto>>> getAttendanceByDate(
            @Parameter(description = "Date to filter attendance records (format: yyyy-MM-dd)", required = true, example = "2025-11-17")
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            HttpServletRequest request) {
        
        log.info("AttendanceController :: getAttendanceByDate() :: fetching :: attendance for date: {}", date);
        
        List<AttendanceResponseDto> response = attendanceService.getAttendanceByDate(date);
        APIResponse<List<AttendanceResponseDto>> apiResponse = APIResponse.success(
                response, 
                "Attendance records retrieved successfully", 
                request.getRequestURI()
        );
        
        log.info("AttendanceController :: getAttendanceByDate() :: completed :: {} attendance records found for date", response.size());
        return ResponseEntity.ok(apiResponse);
    }

    @PutMapping("/{id}")
    @Operation(
            summary = "Update an existing attendance record",
            description = "Updates an existing attendance record with the provided details."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Attendance record updated successfully",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid input or attendance already recorded",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class))),
            @ApiResponse(responseCode = "404", description = "Attendance record, student, or batch not found",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class)))
    })
    public ResponseEntity<APIResponse<AttendanceResponseDto>> updateAttendance(
            @Parameter(description = "Unique identifier of the attendance record to update", required = true)
            @PathVariable UUID id,
            @Parameter(description = "Updated attendance details", required = true)
            @Valid @RequestBody AttendanceRequestDto attendanceRequestDto,
            HttpServletRequest request) {
        
        log.info("AttendanceController :: updateAttendance() :: updating :: attendance with ID: {}", id);
        
        AttendanceResponseDto response = attendanceService.updateAttendance(id, attendanceRequestDto);
        APIResponse<AttendanceResponseDto> apiResponse = APIResponse.success(
                response, 
                "Attendance record updated successfully", 
                request.getRequestURI()
        );
        
        log.info("AttendanceController :: updateAttendance() :: completed :: attendance updated");
        return ResponseEntity.ok(apiResponse);
    }

    @DeleteMapping("/{id}")
    @Operation(
            summary = "Delete an attendance record",
            description = "Permanently deletes an attendance record from the system. This action cannot be undone."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Attendance record deleted successfully",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class))),
            @ApiResponse(responseCode = "404", description = "Attendance record not found",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = APIResponse.class)))
    })
    public ResponseEntity<APIResponse<String>> deleteAttendance(
            @Parameter(description = "Unique identifier of the attendance record to delete", required = true)
            @PathVariable UUID id,
            HttpServletRequest request) {
        
        log.info("AttendanceController :: deleteAttendance() :: deleting :: attendance with ID: {}", id);
        
        attendanceService.deleteAttendance(id);
        APIResponse<String> apiResponse = APIResponse.success(
                null, 
                "Attendance record deleted successfully", 
                request.getRequestURI()
        );
        
        log.info("AttendanceController :: deleteAttendance() :: completed :: attendance with ID: {} deleted", id);
        return ResponseEntity.ok(apiResponse);
    }
}