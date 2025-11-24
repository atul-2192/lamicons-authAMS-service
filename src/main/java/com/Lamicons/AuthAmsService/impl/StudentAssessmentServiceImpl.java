package com.Lamicons.AuthAmsService.impl;

import com.Lamicons.AuthAmsService.dto.request.StudentAssessmentRequestDto;
import com.Lamicons.AuthAmsService.dto.response.StudentAssessmentResponseDto;
import com.Lamicons.AuthAmsService.entity.Assessment;
import com.Lamicons.AuthAmsService.entity.Student;
import com.Lamicons.AuthAmsService.entity.StudentAssessment;
import com.Lamicons.AuthAmsService.exception.BadRequestException;
import com.Lamicons.AuthAmsService.exception.ResourceNotFoundException;
import com.Lamicons.AuthAmsService.repository.AssessmentRepository;
import com.Lamicons.AuthAmsService.repository.StudentAssessmentRepository;
import com.Lamicons.AuthAmsService.repository.StudentRepository;
import com.Lamicons.AuthAmsService.service.StudentAssessmentService;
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
public class StudentAssessmentServiceImpl implements StudentAssessmentService {

    private final StudentAssessmentRepository studentAssessmentRepository;
    private final StudentRepository studentRepository;
    private final AssessmentRepository assessmentRepository;

    @Override
    @Transactional
    public StudentAssessmentResponseDto createStudentAssessment(StudentAssessmentRequestDto studentAssessmentRequestDto) {
        log.info("StudentAssessmentServiceImpl :: createStudentAssessment() :: validating :: student ID: {} for assessment ID: {}", 
                studentAssessmentRequestDto.getStudentId(), studentAssessmentRequestDto.getAssessmentId());
        
        // Validate student exists
        Student student = studentRepository.findById(studentAssessmentRequestDto.getStudentId())
                .orElseThrow(() -> {
                    log.error("StudentAssessmentServiceImpl :: createStudentAssessment() :: student_not_found :: student ID: {}", studentAssessmentRequestDto.getStudentId());
                    return new ResourceNotFoundException("Student", "id", studentAssessmentRequestDto.getStudentId());
                });

        // Validate assessment exists
        Assessment assessment = assessmentRepository.findById(studentAssessmentRequestDto.getAssessmentId())
                .orElseThrow(() -> {
                    log.error("StudentAssessmentServiceImpl :: createStudentAssessment() :: assessment_not_found :: assessment ID: {}", studentAssessmentRequestDto.getAssessmentId());
                    return new ResourceNotFoundException("Assessment", "id", studentAssessmentRequestDto.getAssessmentId());
                });

        // Check if student assessment already exists
        if (studentAssessmentRepository.existsByStudentIdAndAssessmentId(studentAssessmentRequestDto.getStudentId(), studentAssessmentRequestDto.getAssessmentId())) {
            log.warn("StudentAssessmentServiceImpl :: createStudentAssessment() :: validation_failed :: student assessment already exists for student ID: {} and assessment ID: {}", 
                    studentAssessmentRequestDto.getStudentId(), studentAssessmentRequestDto.getAssessmentId());
            throw new BadRequestException("Student assessment already exists for this student and assessment");
        }

        log.debug("StudentAssessmentServiceImpl :: createStudentAssessment() :: mapping :: request DTO to entity");
        StudentAssessment studentAssessment = MapperUtil.toStudentAssessmentEntity(studentAssessmentRequestDto, student, assessment);
        
        log.info("StudentAssessmentServiceImpl :: createStudentAssessment() :: saving :: student assessment entity");
        StudentAssessment savedStudentAssessment = studentAssessmentRepository.save(studentAssessment);
        
        log.info("StudentAssessmentServiceImpl :: createStudentAssessment() :: completed :: student assessment created with ID: {}", savedStudentAssessment.getId());
        return MapperUtil.toStudentAssessmentResponseDto(savedStudentAssessment);
    }

    @Override
    @Transactional(readOnly = true)
    public StudentAssessmentResponseDto getStudentAssessmentById(UUID id) {
        log.info("StudentAssessmentServiceImpl :: getStudentAssessmentById() :: fetching :: student assessment with ID: {}", id);
        
        StudentAssessment studentAssessment = studentAssessmentRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("StudentAssessmentServiceImpl :: getStudentAssessmentById() :: not_found :: student assessment with ID: {}", id);
                    return new ResourceNotFoundException("StudentAssessment", "id", id);
                });
        
        log.info("StudentAssessmentServiceImpl :: getStudentAssessmentById() :: completed :: student assessment found");
        return MapperUtil.toStudentAssessmentResponseDto(studentAssessment);
    }

    @Override
    @Transactional(readOnly = true)
    public List<StudentAssessmentResponseDto> getAllStudentAssessments() {
        log.info("StudentAssessmentServiceImpl :: getAllStudentAssessments() :: fetching :: all student assessments");
        
        List<StudentAssessment> studentAssessments = studentAssessmentRepository.findAll();
        log.info("StudentAssessmentServiceImpl :: getAllStudentAssessments() :: mapping :: {} student assessments found", studentAssessments.size());
        
        List<StudentAssessmentResponseDto> responseList = studentAssessments.stream()
                .map(MapperUtil::toStudentAssessmentResponseDto)
                .toList();
        
        log.info("StudentAssessmentServiceImpl :: getAllStudentAssessments() :: completed :: {} student assessment DTOs mapped", responseList.size());
        return responseList;
    }

    @Override
    @Transactional(readOnly = true)
    public List<StudentAssessmentResponseDto> getStudentAssessmentsByStudentId(UUID studentId) {
        log.info("StudentAssessmentServiceImpl :: getStudentAssessmentsByStudentId() :: fetching :: assessments for student ID: {}", studentId);
        
        // Validate student exists
        if (!studentRepository.existsById(studentId)) {
            log.error("StudentAssessmentServiceImpl :: getStudentAssessmentsByStudentId() :: student_not_found :: student ID: {}", studentId);
            throw new ResourceNotFoundException("Student", "id", studentId);
        }

        List<StudentAssessment> studentAssessments = studentAssessmentRepository.findByStudentIdOrderByAssessmentDateAsc(studentId);
        log.info("StudentAssessmentServiceImpl :: getStudentAssessmentsByStudentId() :: mapping :: {} student assessments found", studentAssessments.size());
        
        List<StudentAssessmentResponseDto> responseList = studentAssessments.stream()
                .map(MapperUtil::toStudentAssessmentResponseDto)
                .toList();
        
        log.info("StudentAssessmentServiceImpl :: getStudentAssessmentsByStudentId() :: completed :: {} student assessment DTOs mapped", responseList.size());
        return responseList;
    }

    @Override
    @Transactional(readOnly = true)
    public List<StudentAssessmentResponseDto> getStudentAssessmentsByAssessmentId(UUID assessmentId) {
        log.info("StudentAssessmentServiceImpl :: getStudentAssessmentsByAssessmentId() :: fetching :: student assessments for assessment ID: {}", assessmentId);
        
        // Validate assessment exists
        if (!assessmentRepository.existsById(assessmentId)) {
            log.error("StudentAssessmentServiceImpl :: getStudentAssessmentsByAssessmentId() :: assessment_not_found :: assessment ID: {}", assessmentId);
            throw new ResourceNotFoundException("Assessment", "id", assessmentId);
        }

        List<StudentAssessment> studentAssessments = studentAssessmentRepository.findByAssessmentId(assessmentId);
        log.info("StudentAssessmentServiceImpl :: getStudentAssessmentsByAssessmentId() :: mapping :: {} student assessments found", studentAssessments.size());
        
        List<StudentAssessmentResponseDto> responseList = studentAssessments.stream()
                .map(MapperUtil::toStudentAssessmentResponseDto)
                .toList();
        
        log.info("StudentAssessmentServiceImpl :: getStudentAssessmentsByAssessmentId() :: completed :: {} student assessment DTOs mapped", responseList.size());
        return responseList;
    }

    @Override
    @Transactional
    public StudentAssessmentResponseDto updateStudentAssessment(UUID id, StudentAssessmentRequestDto studentAssessmentRequestDto) {
        log.info("StudentAssessmentServiceImpl :: updateStudentAssessment() :: updating :: student assessment with ID: {}", id);
        
        StudentAssessment existingStudentAssessment = studentAssessmentRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("StudentAssessmentServiceImpl :: updateStudentAssessment() :: not_found :: student assessment with ID: {}", id);
                    return new ResourceNotFoundException("StudentAssessment", "id", id);
                });

        // Validate student exists
        Student student = studentRepository.findById(studentAssessmentRequestDto.getStudentId())
                .orElseThrow(() -> {
                    log.error("StudentAssessmentServiceImpl :: updateStudentAssessment() :: student_not_found :: student ID: {}", studentAssessmentRequestDto.getStudentId());
                    return new ResourceNotFoundException("Student", "id", studentAssessmentRequestDto.getStudentId());
                });

        // Validate assessment exists
        Assessment assessment = assessmentRepository.findById(studentAssessmentRequestDto.getAssessmentId())
                .orElseThrow(() -> {
                    log.error("StudentAssessmentServiceImpl :: updateStudentAssessment() :: assessment_not_found :: assessment ID: {}", studentAssessmentRequestDto.getAssessmentId());
                    return new ResourceNotFoundException("Assessment", "id", studentAssessmentRequestDto.getAssessmentId());
                });

        // Check if the new combination conflicts with another student assessment (only if changed)
        if ((!existingStudentAssessment.getStudent().getId().equals(studentAssessmentRequestDto.getStudentId()) || 
             !existingStudentAssessment.getAssessment().getId().equals(studentAssessmentRequestDto.getAssessmentId())) &&
            studentAssessmentRepository.existsByStudentIdAndAssessmentId(studentAssessmentRequestDto.getStudentId(), studentAssessmentRequestDto.getAssessmentId())) {
            log.warn("StudentAssessmentServiceImpl :: updateStudentAssessment() :: validation_failed :: student assessment already exists for student ID: {} and assessment ID: {}", 
                    studentAssessmentRequestDto.getStudentId(), studentAssessmentRequestDto.getAssessmentId());
            throw new BadRequestException("Student assessment already exists for this student and assessment");
        }

        log.debug("StudentAssessmentServiceImpl :: updateStudentAssessment() :: updating_fields :: student assessment");
        existingStudentAssessment.setScore(studentAssessmentRequestDto.getScore());
        existingStudentAssessment.setPassed(studentAssessmentRequestDto.getPassed());
        existingStudentAssessment.setStudent(student);
        existingStudentAssessment.setAssessment(assessment);

        log.info("StudentAssessmentServiceImpl :: updateStudentAssessment() :: saving :: updated student assessment");
        StudentAssessment updatedStudentAssessment = studentAssessmentRepository.save(existingStudentAssessment);
        
        log.info("StudentAssessmentServiceImpl :: updateStudentAssessment() :: completed :: student assessment updated with ID: {}", updatedStudentAssessment.getId());
        return MapperUtil.toStudentAssessmentResponseDto(updatedStudentAssessment);
    }

    @Override
    @Transactional
    public void deleteStudentAssessment(UUID id) {
        log.info("StudentAssessmentServiceImpl :: deleteStudentAssessment() :: deleting :: student assessment with ID: {}", id);
        
        StudentAssessment studentAssessment = studentAssessmentRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("StudentAssessmentServiceImpl :: deleteStudentAssessment() :: not_found :: student assessment with ID: {}", id);
                    return new ResourceNotFoundException("StudentAssessment", "id", id);
                });

        log.debug("StudentAssessmentServiceImpl :: deleteStudentAssessment() :: removing :: student assessment");
        studentAssessmentRepository.delete(studentAssessment);
        log.info("StudentAssessmentServiceImpl :: deleteStudentAssessment() :: completed :: student assessment deleted with ID: {}", id);
    }
}