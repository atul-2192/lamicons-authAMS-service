package com.Lamicons.AuthAmsService.impl;

import com.Lamicons.AuthAmsService.dto.request.AssessmentRequestDto;
import com.Lamicons.AuthAmsService.dto.response.AssessmentResponseDto;
import com.Lamicons.AuthAmsService.entity.Assessment;
import com.Lamicons.AuthAmsService.entity.Batch;
import com.Lamicons.AuthAmsService.exception.ResourceNotFoundException;
import com.Lamicons.AuthAmsService.repository.AssessmentRepository;
import com.Lamicons.AuthAmsService.repository.BatchRepository;
import com.Lamicons.AuthAmsService.service.AssessmentService;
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
public class AssessmentServiceImpl implements AssessmentService {

    private final AssessmentRepository assessmentRepository;
    private final BatchRepository batchRepository;

    @Override
    @Transactional
    public AssessmentResponseDto createAssessment(AssessmentRequestDto assessmentRequestDto) {
        log.info("AssessmentServiceImpl :: createAssessment() :: validating :: assessment title: {} for batch ID: {}", 
                assessmentRequestDto.getTitle(), assessmentRequestDto.getBatchId());
        
        // Validate batch exists
        Batch batch = batchRepository.findById(assessmentRequestDto.getBatchId())
                .orElseThrow(() -> {
                    log.error("AssessmentServiceImpl :: createAssessment() :: batch_not_found :: batch ID: {}", assessmentRequestDto.getBatchId());
                    return new ResourceNotFoundException("Batch", "id", assessmentRequestDto.getBatchId());
                });

        log.debug("AssessmentServiceImpl :: createAssessment() :: batch_found :: batch: {}", batch.getBatchName());
        log.debug("AssessmentServiceImpl :: createAssessment() :: mapping :: request DTO to entity");
        Assessment assessment = MapperUtil.toAssessmentEntity(assessmentRequestDto, batch);
        
        log.info("AssessmentServiceImpl :: createAssessment() :: saving :: assessment entity: {}", assessment.getTitle());
        Assessment savedAssessment = assessmentRepository.save(assessment);
        
        log.info("AssessmentServiceImpl :: createAssessment() :: completed :: assessment created with ID: {}", savedAssessment.getId());
        return MapperUtil.toAssessmentResponseDto(savedAssessment);
    }

    @Override
    @Transactional(readOnly = true)
    public AssessmentResponseDto getAssessmentById(UUID id) {
        log.info("AssessmentServiceImpl :: getAssessmentById() :: fetching :: assessment with ID: {}", id);
        
        Assessment assessment = assessmentRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("AssessmentServiceImpl :: getAssessmentById() :: not_found :: assessment with ID: {}", id);
                    return new ResourceNotFoundException("Assessment", "id", id);
                });
        
        log.info("AssessmentServiceImpl :: getAssessmentById() :: completed :: assessment found: {}", assessment.getTitle());
        return MapperUtil.toAssessmentResponseDto(assessment);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AssessmentResponseDto> getAllAssessments() {
        log.info("AssessmentServiceImpl :: getAllAssessments() :: fetching :: all assessments");
        
        List<Assessment> assessments = assessmentRepository.findAll();
        log.info("AssessmentServiceImpl :: getAllAssessments() :: mapping :: {} assessments found", assessments.size());
        
        List<AssessmentResponseDto> responseList = assessments.stream()
                .map(MapperUtil::toAssessmentResponseDto)
                .toList();
        
        log.info("AssessmentServiceImpl :: getAllAssessments() :: completed :: {} assessment DTOs mapped", responseList.size());
        return responseList;
    }

    @Override
    @Transactional(readOnly = true)
    public List<AssessmentResponseDto> getAssessmentsByBatchId(UUID batchId) {
        log.info("AssessmentServiceImpl :: getAssessmentsByBatchId() :: fetching :: assessments for batch ID: {}", batchId);
        
        // Validate batch exists
        if (!batchRepository.existsById(batchId)) {
            log.error("AssessmentServiceImpl :: getAssessmentsByBatchId() :: batch_not_found :: batch ID: {}", batchId);
            throw new ResourceNotFoundException("Batch", "id", batchId);
        }

        List<Assessment> assessments = assessmentRepository.findByBatchIdOrderByDateAsc(batchId);
        log.info("AssessmentServiceImpl :: getAssessmentsByBatchId() :: mapping :: {} assessments found for batch", assessments.size());
        
        List<AssessmentResponseDto> responseList = assessments.stream()
                .map(MapperUtil::toAssessmentResponseDto)
                .toList();
        
        log.info("AssessmentServiceImpl :: getAssessmentsByBatchId() :: completed :: {} assessment DTOs mapped", responseList.size());
        return responseList;
    }

    @Override
    @Transactional
    public AssessmentResponseDto updateAssessment(UUID id, AssessmentRequestDto assessmentRequestDto) {
        log.info("AssessmentServiceImpl :: updateAssessment() :: updating :: assessment with ID: {} to title: {}", id, assessmentRequestDto.getTitle());
        
        Assessment existingAssessment = assessmentRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("AssessmentServiceImpl :: updateAssessment() :: not_found :: assessment with ID: {}", id);
                    return new ResourceNotFoundException("Assessment", "id", id);
                });

        // Validate batch exists
        Batch batch = batchRepository.findById(assessmentRequestDto.getBatchId())
                .orElseThrow(() -> {
                    log.error("AssessmentServiceImpl :: updateAssessment() :: batch_not_found :: batch ID: {}", assessmentRequestDto.getBatchId());
                    return new ResourceNotFoundException("Batch", "id", assessmentRequestDto.getBatchId());
                });

        log.debug("AssessmentServiceImpl :: updateAssessment() :: updating_fields :: assessment: {}", existingAssessment.getTitle());
        existingAssessment.setTitle(assessmentRequestDto.getTitle());
        existingAssessment.setDate(assessmentRequestDto.getDate());
        existingAssessment.setBatch(batch);

        log.info("AssessmentServiceImpl :: updateAssessment() :: saving :: updated assessment");
        Assessment updatedAssessment = assessmentRepository.save(existingAssessment);
        
        log.info("AssessmentServiceImpl :: updateAssessment() :: completed :: assessment updated with ID: {}", updatedAssessment.getId());
        return MapperUtil.toAssessmentResponseDto(updatedAssessment);
    }

    @Override
    @Transactional
    public void deleteAssessment(UUID id) {
        log.info("AssessmentServiceImpl :: deleteAssessment() :: deleting :: assessment with ID: {}", id);
        
        Assessment assessment = assessmentRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("AssessmentServiceImpl :: deleteAssessment() :: not_found :: assessment with ID: {}", id);
                    return new ResourceNotFoundException("Assessment", "id", id);
                });

        log.debug("AssessmentServiceImpl :: deleteAssessment() :: removing :: assessment: {}", assessment.getTitle());
        assessmentRepository.delete(assessment);
        log.info("AssessmentServiceImpl :: deleteAssessment() :: completed :: assessment deleted with ID: {}", id);
    }
}