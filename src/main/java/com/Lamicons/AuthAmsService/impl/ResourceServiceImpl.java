package com.Lamicons.AuthAmsService.impl;

import com.Lamicons.AuthAmsService.dto.request.ResourceRequestDto;
import com.Lamicons.AuthAmsService.dto.response.ResourceResponseDto;
import com.Lamicons.AuthAmsService.entity.Batch;
import com.Lamicons.AuthAmsService.entity.Resource;
import com.Lamicons.AuthAmsService.exception.ResourceNotFoundException;
import com.Lamicons.AuthAmsService.repository.BatchRepository;
import com.Lamicons.AuthAmsService.repository.ResourceRepository;
import com.Lamicons.AuthAmsService.service.ResourceService;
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
public class ResourceServiceImpl implements ResourceService {

    private final ResourceRepository resourceRepository;
    private final BatchRepository batchRepository;

    @Override
    @Transactional
    public ResourceResponseDto createResource(ResourceRequestDto resourceRequestDto) {
        log.info("ResourceServiceImpl :: createResource() :: validating :: resource title: {} for batch ID: {}", 
                resourceRequestDto.getTitle(), resourceRequestDto.getBatchId());
        
        // Validate batch exists
        Batch batch = batchRepository.findById(resourceRequestDto.getBatchId())
                .orElseThrow(() -> {
                    log.error("ResourceServiceImpl :: createResource() :: batch_not_found :: batch ID: {}", resourceRequestDto.getBatchId());
                    return new ResourceNotFoundException("Batch", "id", resourceRequestDto.getBatchId());
                });

        log.debug("ResourceServiceImpl :: createResource() :: batch_found :: batch: {}", batch.getBatchName());
        log.debug("ResourceServiceImpl :: createResource() :: mapping :: request DTO to entity");
        Resource resource = MapperUtil.toResourceEntity(resourceRequestDto, batch);
        
        log.info("ResourceServiceImpl :: createResource() :: saving :: resource entity: {}", resource.getTitle());
        Resource savedResource = resourceRepository.save(resource);
        
        log.info("ResourceServiceImpl :: createResource() :: completed :: resource created with ID: {}", savedResource.getId());
        return MapperUtil.toResourceResponseDto(savedResource);
    }

    @Override
    @Transactional(readOnly = true)
    public ResourceResponseDto getResourceById(UUID id) {
        log.info("ResourceServiceImpl :: getResourceById() :: fetching :: resource with ID: {}", id);
        
        Resource resource = resourceRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("ResourceServiceImpl :: getResourceById() :: not_found :: resource with ID: {}", id);
                    return new ResourceNotFoundException("Resource", "id", id);
                });
        
        log.info("ResourceServiceImpl :: getResourceById() :: completed :: resource found: {}", resource.getTitle());
        return MapperUtil.toResourceResponseDto(resource);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ResourceResponseDto> getAllResources() {
        log.info("ResourceServiceImpl :: getAllResources() :: fetching :: all resources");
        
        List<Resource> resources = resourceRepository.findAll();
        log.info("ResourceServiceImpl :: getAllResources() :: mapping :: {} resources found", resources.size());
        
        List<ResourceResponseDto> responseList = resources.stream()
                .map(MapperUtil::toResourceResponseDto)
                .toList();
        
        log.info("ResourceServiceImpl :: getAllResources() :: completed :: {} resource DTOs mapped", responseList.size());
        return responseList;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ResourceResponseDto> getResourcesByBatchId(UUID batchId) {
        log.info("ResourceServiceImpl :: getResourcesByBatchId() :: fetching :: resources for batch ID: {}", batchId);
        
        // Validate batch exists
        if (!batchRepository.existsById(batchId)) {
            log.error("ResourceServiceImpl :: getResourcesByBatchId() :: batch_not_found :: batch ID: {}", batchId);
            throw new ResourceNotFoundException("Batch", "id", batchId);
        }

        List<Resource> resources = resourceRepository.findByBatchId(batchId);
        log.info("ResourceServiceImpl :: getResourcesByBatchId() :: mapping :: {} resources found for batch", resources.size());
        
        List<ResourceResponseDto> responseList = resources.stream()
                .map(MapperUtil::toResourceResponseDto)
                .toList();
        
        log.info("ResourceServiceImpl :: getResourcesByBatchId() :: completed :: {} resource DTOs mapped", responseList.size());
        return responseList;
    }

    @Override
    @Transactional
    public ResourceResponseDto updateResource(UUID id, ResourceRequestDto resourceRequestDto) {
        log.info("ResourceServiceImpl :: updateResource() :: updating :: resource with ID: {} to title: {}", id, resourceRequestDto.getTitle());
        
        Resource existingResource = resourceRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("ResourceServiceImpl :: updateResource() :: not_found :: resource with ID: {}", id);
                    return new ResourceNotFoundException("Resource", "id", id);
                });

        // Validate batch exists
        Batch batch = batchRepository.findById(resourceRequestDto.getBatchId())
                .orElseThrow(() -> {
                    log.error("ResourceServiceImpl :: updateResource() :: batch_not_found :: batch ID: {}", resourceRequestDto.getBatchId());
                    return new ResourceNotFoundException("Batch", "id", resourceRequestDto.getBatchId());
                });

        log.debug("ResourceServiceImpl :: updateResource() :: updating_fields :: resource: {}", existingResource.getTitle());
        existingResource.setTitle(resourceRequestDto.getTitle());
        existingResource.setType(resourceRequestDto.getType());
        existingResource.setUrl(resourceRequestDto.getUrl());
        existingResource.setBatch(batch);

        log.info("ResourceServiceImpl :: updateResource() :: saving :: updated resource");
        Resource updatedResource = resourceRepository.save(existingResource);
        
        log.info("ResourceServiceImpl :: updateResource() :: completed :: resource updated with ID: {}", updatedResource.getId());
        return MapperUtil.toResourceResponseDto(updatedResource);
    }

    @Override
    @Transactional
    public void deleteResource(UUID id) {
        log.info("ResourceServiceImpl :: deleteResource() :: deleting :: resource with ID: {}", id);
        
        Resource resource = resourceRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("ResourceServiceImpl :: deleteResource() :: not_found :: resource with ID: {}", id);
                    return new ResourceNotFoundException("Resource", "id", id);
                });

        log.debug("ResourceServiceImpl :: deleteResource() :: removing :: resource: {}", resource.getTitle());
        resourceRepository.delete(resource);
        log.info("ResourceServiceImpl :: deleteResource() :: completed :: resource deleted with ID: {}", id);
    }
}