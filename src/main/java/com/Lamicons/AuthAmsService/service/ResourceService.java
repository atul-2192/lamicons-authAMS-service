package com.Lamicons.AuthAmsService.service;

import com.Lamicons.AuthAmsService.dto.request.ResourceRequestDto;
import com.Lamicons.AuthAmsService.dto.response.ResourceResponseDto;

import java.util.List;
import java.util.UUID;

public interface ResourceService {
    
    ResourceResponseDto createResource(ResourceRequestDto resourceRequestDto);
    
    ResourceResponseDto getResourceById(UUID id);
    
    List<ResourceResponseDto> getAllResources();
    
    List<ResourceResponseDto> getResourcesByBatchId(UUID batchId);
    
    ResourceResponseDto updateResource(UUID id, ResourceRequestDto resourceRequestDto);
    
    void deleteResource(UUID id);
}