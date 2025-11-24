package com.Lamicons.AuthAmsService.impl;

import com.Lamicons.AuthAmsService.dto.request.BatchRequestDto;
import com.Lamicons.AuthAmsService.dto.response.BatchResponseDto;
import com.Lamicons.AuthAmsService.entity.Batch;
import com.Lamicons.AuthAmsService.entity.Course;
import com.Lamicons.AuthAmsService.exception.BadRequestException;
import com.Lamicons.AuthAmsService.exception.ResourceNotFoundException;
import com.Lamicons.AuthAmsService.repository.BatchRepository;
import com.Lamicons.AuthAmsService.repository.CourseRepository;
import com.Lamicons.AuthAmsService.service.BatchService;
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
public class BatchServiceImpl implements BatchService {

    private final BatchRepository batchRepository;
    private final CourseRepository courseRepository;

    @Override
    @Transactional
    public BatchResponseDto createBatch(BatchRequestDto batchRequestDto) {
        log.info("BatchServiceImpl :: createBatch() :: validating :: batch name: {} for course ID: {}", 
                batchRequestDto.getBatchName(), batchRequestDto.getCourseId());
        
        // Validate course exists
        Course course = courseRepository.findById(batchRequestDto.getCourseId())
                .orElseThrow(() -> {
                    log.error("BatchServiceImpl :: createBatch() :: course_not_found :: course ID: {}", batchRequestDto.getCourseId());
                    return new ResourceNotFoundException("Course", "id", batchRequestDto.getCourseId());
                });

        log.debug("BatchServiceImpl :: createBatch() :: course_found :: course: {}", course.getName());

        // Check if batch name already exists
        if (batchRepository.existsByBatchName(batchRequestDto.getBatchName())) {
            log.warn("BatchServiceImpl :: createBatch() :: validation_failed :: batch name already exists: {}", batchRequestDto.getBatchName());
            throw new BadRequestException("Batch with name '" + batchRequestDto.getBatchName() + "' already exists");
        }

        log.debug("BatchServiceImpl :: createBatch() :: mapping :: request DTO to entity");
        Batch batch = MapperUtil.toBatchEntity(batchRequestDto, course);
        
        log.info("BatchServiceImpl :: createBatch() :: saving :: batch entity: {}", batch.getBatchName());
        Batch savedBatch = batchRepository.save(batch);
        
        log.info("BatchServiceImpl :: createBatch() :: completed :: batch created with ID: {}", savedBatch.getId());
        return MapperUtil.toBatchResponseDto(savedBatch);
    }

    @Override
    @Transactional(readOnly = true)
    public BatchResponseDto getBatchById(UUID id) {
        log.info("BatchServiceImpl :: getBatchById() :: fetching :: batch with ID: {}", id);
        
        Batch batch = batchRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("BatchServiceImpl :: getBatchById() :: not_found :: batch with ID: {}", id);
                    return new ResourceNotFoundException("Batch", "id", id);
                });
        
        log.info("BatchServiceImpl :: getBatchById() :: completed :: batch found: {}", batch.getBatchName());
        return MapperUtil.toBatchResponseDto(batch);
    }

    @Override
    @Transactional(readOnly = true)
    public List<BatchResponseDto> getAllBatches() {
        log.info("BatchServiceImpl :: getAllBatches() :: fetching :: all batches");
        
        List<Batch> batches = batchRepository.findAll();
        log.info("BatchServiceImpl :: getAllBatches() :: mapping :: {} batches found", batches.size());
        
        List<BatchResponseDto> responseList = batches.stream()
                .map(MapperUtil::toBatchResponseDto)
                .toList();
        
        log.info("BatchServiceImpl :: getAllBatches() :: completed :: {} batch DTOs mapped", responseList.size());
        return responseList;
    }

    @Override
    @Transactional(readOnly = true)
    public List<BatchResponseDto> getBatchesByCourseId(UUID courseId) {
        log.info("Fetching batches for course ID: {}", courseId);
        
        // Validate course exists
        if (!courseRepository.existsById(courseId)) {
            throw new ResourceNotFoundException("Course", "id", courseId);
        }

        List<Batch> batches = batchRepository.findByCourseId(courseId);
        return batches.stream()
                .map(MapperUtil::toBatchResponseDto)
                .toList();
    }

    @Override
    @Transactional
    public BatchResponseDto updateBatch(UUID id, BatchRequestDto batchRequestDto) {
        log.info("Updating batch with ID: {}", id);
        
        Batch existingBatch = batchRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Batch", "id", id));

        // Validate course exists
        Course course = courseRepository.findById(batchRequestDto.getCourseId())
                .orElseThrow(() -> new ResourceNotFoundException("Course", "id", batchRequestDto.getCourseId()));

        // Check if the new batch name conflicts with another batch
        if (!existingBatch.getBatchName().equals(batchRequestDto.getBatchName()) &&
            batchRepository.existsByBatchName(batchRequestDto.getBatchName())) {
            throw new BadRequestException("Batch with name '" + batchRequestDto.getBatchName() + "' already exists");
        }

        existingBatch.setBatchName(batchRequestDto.getBatchName());
        existingBatch.setStartDate(batchRequestDto.getStartDate());
        existingBatch.setEndDate(batchRequestDto.getEndDate());
        existingBatch.setCourse(course);

        Batch updatedBatch = batchRepository.save(existingBatch);
        
        log.info("Batch updated successfully with ID: {}", updatedBatch.getId());
        return MapperUtil.toBatchResponseDto(updatedBatch);
    }

    @Override
    @Transactional
    public void deleteBatch(UUID id) {
        log.info("Deleting batch with ID: {}", id);
        
        Batch batch = batchRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Batch", "id", id));

        batchRepository.delete(batch);
        log.info("Batch deleted successfully with ID: {}", id);
    }
}