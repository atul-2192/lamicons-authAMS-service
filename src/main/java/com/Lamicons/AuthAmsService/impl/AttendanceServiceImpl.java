package com.Lamicons.AuthAmsService.impl;

import com.Lamicons.AuthAmsService.dto.request.AttendanceRequestDto;
import com.Lamicons.AuthAmsService.dto.response.AttendanceResponseDto;
import com.Lamicons.AuthAmsService.entity.Batch;
import com.Lamicons.AuthAmsService.entity.Student;
import com.Lamicons.AuthAmsService.entity.StudentAttendance;
import com.Lamicons.AuthAmsService.exception.BadRequestException;
import com.Lamicons.AuthAmsService.exception.ResourceNotFoundException;
import com.Lamicons.AuthAmsService.repository.BatchRepository;
import com.Lamicons.AuthAmsService.repository.StudentAttendanceRepository;
import com.Lamicons.AuthAmsService.repository.StudentRepository;
import com.Lamicons.AuthAmsService.service.AttendanceService;
import com.Lamicons.AuthAmsService.util.MapperUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class AttendanceServiceImpl implements AttendanceService {

    private final StudentAttendanceRepository studentAttendanceRepository;
    private final StudentRepository studentRepository;
    private final BatchRepository batchRepository;

    @Override
    @Transactional
    public AttendanceResponseDto createAttendance(AttendanceRequestDto attendanceRequestDto) {
        log.info("AttendanceServiceImpl :: createAttendance() :: validating :: student ID: {} for batch ID: {} on date: {}", 
                attendanceRequestDto.getStudentId(), attendanceRequestDto.getBatchId(), attendanceRequestDto.getDate());
        
        // Validate student exists
        Student student = studentRepository.findById(attendanceRequestDto.getStudentId())
                .orElseThrow(() -> {
                    log.error("AttendanceServiceImpl :: createAttendance() :: student_not_found :: student ID: {}", attendanceRequestDto.getStudentId());
                    return new ResourceNotFoundException("Student", "id", attendanceRequestDto.getStudentId());
                });

        // Validate batch exists
        Batch batch = batchRepository.findById(attendanceRequestDto.getBatchId())
                .orElseThrow(() -> {
                    log.error("AttendanceServiceImpl :: createAttendance() :: batch_not_found :: batch ID: {}", attendanceRequestDto.getBatchId());
                    return new ResourceNotFoundException("Batch", "id", attendanceRequestDto.getBatchId());
                });

        // Check if attendance already exists for this student, batch, and date
        if (studentAttendanceRepository.existsByStudentIdAndBatchIdAndDate(
                attendanceRequestDto.getStudentId(), 
                attendanceRequestDto.getBatchId(), 
                attendanceRequestDto.getDate())) {
            log.warn("AttendanceServiceImpl :: createAttendance() :: validation_failed :: attendance already exists for student ID: {}, batch ID: {} on date: {}", 
                    attendanceRequestDto.getStudentId(), attendanceRequestDto.getBatchId(), attendanceRequestDto.getDate());
            throw new BadRequestException("Attendance already recorded for this student, batch, and date");
        }

        log.debug("AttendanceServiceImpl :: createAttendance() :: mapping :: request DTO to entity");
        StudentAttendance attendance = MapperUtil.toStudentAttendanceEntity(attendanceRequestDto, student, batch);
        
        log.info("AttendanceServiceImpl :: createAttendance() :: saving :: attendance entity");
        StudentAttendance savedAttendance = studentAttendanceRepository.save(attendance);
        
        log.info("AttendanceServiceImpl :: createAttendance() :: completed :: attendance created with ID: {}", savedAttendance.getId());
        return MapperUtil.toAttendanceResponseDto(savedAttendance);
    }

    @Override
    @Transactional(readOnly = true)
    public AttendanceResponseDto getAttendanceById(UUID id) {
        log.info("AttendanceServiceImpl :: getAttendanceById() :: fetching :: attendance with ID: {}", id);
        
        StudentAttendance attendance = studentAttendanceRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("AttendanceServiceImpl :: getAttendanceById() :: not_found :: attendance with ID: {}", id);
                    return new ResourceNotFoundException("StudentAttendance", "id", id);
                });
        
        log.info("AttendanceServiceImpl :: getAttendanceById() :: completed :: attendance found");
        return MapperUtil.toAttendanceResponseDto(attendance);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AttendanceResponseDto> getAllAttendance() {
        log.info("AttendanceServiceImpl :: getAllAttendance() :: fetching :: all attendance records");
        
        List<StudentAttendance> attendanceList = studentAttendanceRepository.findAll();
        log.info("AttendanceServiceImpl :: getAllAttendance() :: mapping :: {} attendance records found", attendanceList.size());
        
        List<AttendanceResponseDto> responseList = attendanceList.stream()
                .map(MapperUtil::toAttendanceResponseDto)
                .toList();
        
        log.info("AttendanceServiceImpl :: getAllAttendance() :: completed :: {} attendance DTOs mapped", responseList.size());
        return responseList;
    }

    @Override
    @Transactional(readOnly = true)
    public List<AttendanceResponseDto> getAttendanceByStudentId(UUID studentId) {
        log.info("AttendanceServiceImpl :: getAttendanceByStudentId() :: fetching :: attendance for student ID: {}", studentId);
        
        // Validate student exists
        if (!studentRepository.existsById(studentId)) {
            log.error("AttendanceServiceImpl :: getAttendanceByStudentId() :: student_not_found :: student ID: {}", studentId);
            throw new ResourceNotFoundException("Student", "id", studentId);
        }

        List<StudentAttendance> attendanceList = studentAttendanceRepository.findByStudentIdOrderByDateDesc(studentId);
        log.info("AttendanceServiceImpl :: getAttendanceByStudentId() :: mapping :: {} attendance records found for student", attendanceList.size());
        
        List<AttendanceResponseDto> responseList = attendanceList.stream()
                .map(MapperUtil::toAttendanceResponseDto)
                .toList();
        
        log.info("AttendanceServiceImpl :: getAttendanceByStudentId() :: completed :: {} attendance DTOs mapped", responseList.size());
        return responseList;
    }

    @Override
    @Transactional(readOnly = true)
    public List<AttendanceResponseDto> getAttendanceByBatchId(UUID batchId) {
        log.info("AttendanceServiceImpl :: getAttendanceByBatchId() :: fetching :: attendance for batch ID: {}", batchId);
        
        // Validate batch exists
        if (!batchRepository.existsById(batchId)) {
            log.error("AttendanceServiceImpl :: getAttendanceByBatchId() :: batch_not_found :: batch ID: {}", batchId);
            throw new ResourceNotFoundException("Batch", "id", batchId);
        }

        List<StudentAttendance> attendanceList = studentAttendanceRepository.findByBatchId(batchId);
        log.info("AttendanceServiceImpl :: getAttendanceByBatchId() :: mapping :: {} attendance records found for batch", attendanceList.size());
        
        List<AttendanceResponseDto> responseList = attendanceList.stream()
                .map(MapperUtil::toAttendanceResponseDto)
                .toList();
        
        log.info("AttendanceServiceImpl :: getAttendanceByBatchId() :: completed :: {} attendance DTOs mapped", responseList.size());
        return responseList;
    }

    @Override
    @Transactional(readOnly = true)
    public List<AttendanceResponseDto> getAttendanceByDate(LocalDate date) {
        log.info("AttendanceServiceImpl :: getAttendanceByDate() :: fetching :: attendance for date: {}", date);
        
        List<StudentAttendance> attendanceList = studentAttendanceRepository.findByDate(date);
        log.info("AttendanceServiceImpl :: getAttendanceByDate() :: mapping :: {} attendance records found for date", attendanceList.size());
        
        List<AttendanceResponseDto> responseList = attendanceList.stream()
                .map(MapperUtil::toAttendanceResponseDto)
                .toList();
        
        log.info("AttendanceServiceImpl :: getAttendanceByDate() :: completed :: {} attendance DTOs mapped", responseList.size());
        return responseList;
    }

    @Override
    @Transactional
    public AttendanceResponseDto updateAttendance(UUID id, AttendanceRequestDto attendanceRequestDto) {
        log.info("AttendanceServiceImpl :: updateAttendance() :: updating :: attendance with ID: {}", id);
        
        StudentAttendance existingAttendance = studentAttendanceRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("AttendanceServiceImpl :: updateAttendance() :: not_found :: attendance with ID: {}", id);
                    return new ResourceNotFoundException("StudentAttendance", "id", id);
                });

        // Validate student exists
        Student student = studentRepository.findById(attendanceRequestDto.getStudentId())
                .orElseThrow(() -> {
                    log.error("AttendanceServiceImpl :: updateAttendance() :: student_not_found :: student ID: {}", attendanceRequestDto.getStudentId());
                    return new ResourceNotFoundException("Student", "id", attendanceRequestDto.getStudentId());
                });

        // Validate batch exists
        Batch batch = batchRepository.findById(attendanceRequestDto.getBatchId())
                .orElseThrow(() -> {
                    log.error("AttendanceServiceImpl :: updateAttendance() :: batch_not_found :: batch ID: {}", attendanceRequestDto.getBatchId());
                    return new ResourceNotFoundException("Batch", "id", attendanceRequestDto.getBatchId());
                });

        // Check if the new combination conflicts with another attendance record (only if changed)
        if ((!existingAttendance.getStudent().getId().equals(attendanceRequestDto.getStudentId()) || 
             !existingAttendance.getBatch().getId().equals(attendanceRequestDto.getBatchId()) ||
             !existingAttendance.getDate().equals(attendanceRequestDto.getDate())) &&
            studentAttendanceRepository.existsByStudentIdAndBatchIdAndDate(
                    attendanceRequestDto.getStudentId(), 
                    attendanceRequestDto.getBatchId(), 
                    attendanceRequestDto.getDate())) {
            log.warn("AttendanceServiceImpl :: updateAttendance() :: validation_failed :: attendance already exists for student ID: {}, batch ID: {} on date: {}", 
                    attendanceRequestDto.getStudentId(), attendanceRequestDto.getBatchId(), attendanceRequestDto.getDate());
            throw new BadRequestException("Attendance already recorded for this student, batch, and date");
        }

        log.debug("AttendanceServiceImpl :: updateAttendance() :: updating_fields :: attendance");
        existingAttendance.setDate(attendanceRequestDto.getDate());
        existingAttendance.setPresent(attendanceRequestDto.getPresent());
        existingAttendance.setStudent(student);
        existingAttendance.setBatch(batch);

        log.info("AttendanceServiceImpl :: updateAttendance() :: saving :: updated attendance");
        StudentAttendance updatedAttendance = studentAttendanceRepository.save(existingAttendance);
        
        log.info("AttendanceServiceImpl :: updateAttendance() :: completed :: attendance updated with ID: {}", updatedAttendance.getId());
        return MapperUtil.toAttendanceResponseDto(updatedAttendance);
    }

    @Override
    @Transactional
    public void deleteAttendance(UUID id) {
        log.info("AttendanceServiceImpl :: deleteAttendance() :: deleting :: attendance with ID: {}", id);
        
        StudentAttendance attendance = studentAttendanceRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("AttendanceServiceImpl :: deleteAttendance() :: not_found :: attendance with ID: {}", id);
                    return new ResourceNotFoundException("StudentAttendance", "id", id);
                });

        log.debug("AttendanceServiceImpl :: deleteAttendance() :: removing :: attendance");
        studentAttendanceRepository.delete(attendance);
        log.info("AttendanceServiceImpl :: deleteAttendance() :: completed :: attendance deleted with ID: {}", id);
    }
}