package com.Lamicons.AuthAmsService.service;

import com.Lamicons.AuthAmsService.dto.request.SessionRequestDto;
import com.Lamicons.AuthAmsService.dto.response.SessionResponseDto;

import java.util.List;
import java.util.UUID;

public interface SessionService {
    
    SessionResponseDto createSession(SessionRequestDto sessionRequestDto);
    
    SessionResponseDto getSessionById(UUID id);
    
    List<SessionResponseDto> getAllSessions();
    
    List<SessionResponseDto> getSessionsByBatchId(UUID batchId);
    
    SessionResponseDto updateSession(UUID id, SessionRequestDto sessionRequestDto);
    
    void deleteSession(UUID id);
}