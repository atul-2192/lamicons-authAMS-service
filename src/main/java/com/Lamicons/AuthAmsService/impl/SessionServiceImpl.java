package com.Lamicons.AuthAmsService.impl;

import com.Lamicons.AuthAmsService.dto.request.SessionRequestDto;
import com.Lamicons.AuthAmsService.dto.response.SessionResponseDto;
import com.Lamicons.AuthAmsService.entity.Batch;
import com.Lamicons.AuthAmsService.entity.Session;
import com.Lamicons.AuthAmsService.exception.ResourceNotFoundException;
import com.Lamicons.AuthAmsService.repository.BatchRepository;
import com.Lamicons.AuthAmsService.repository.SessionRepository;
import com.Lamicons.AuthAmsService.service.SessionService;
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
public class SessionServiceImpl implements SessionService {

    private final SessionRepository sessionRepository;
    private final BatchRepository batchRepository;

    @Override
    @Transactional
    public SessionResponseDto createSession(SessionRequestDto sessionRequestDto) {
        log.info("SessionServiceImpl :: createSession() :: validating :: session topic: {} for batch ID: {}", 
                sessionRequestDto.getTopic(), sessionRequestDto.getBatchId());
        
        // Validate batch exists
        Batch batch = batchRepository.findById(sessionRequestDto.getBatchId())
                .orElseThrow(() -> {
                    log.error("SessionServiceImpl :: createSession() :: batch_not_found :: batch ID: {}", sessionRequestDto.getBatchId());
                    return new ResourceNotFoundException("Batch", "id", sessionRequestDto.getBatchId());
                });

        log.debug("SessionServiceImpl :: createSession() :: batch_found :: batch: {}", batch.getBatchName());
        log.debug("SessionServiceImpl :: createSession() :: mapping :: request DTO to entity");
        Session session = MapperUtil.toSessionEntity(sessionRequestDto, batch);
        
        log.info("SessionServiceImpl :: createSession() :: saving :: session entity: {}", session.getTopic());
        Session savedSession = sessionRepository.save(session);
        
        log.info("SessionServiceImpl :: createSession() :: completed :: session created with ID: {}", savedSession.getId());
        return MapperUtil.toSessionResponseDto(savedSession);
    }

    @Override
    @Transactional(readOnly = true)
    public SessionResponseDto getSessionById(UUID id) {
        log.info("SessionServiceImpl :: getSessionById() :: fetching :: session with ID: {}", id);
        
        Session session = sessionRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("SessionServiceImpl :: getSessionById() :: not_found :: session with ID: {}", id);
                    return new ResourceNotFoundException("Session", "id", id);
                });
        
        log.info("SessionServiceImpl :: getSessionById() :: completed :: session found: {}", session.getTopic());
        return MapperUtil.toSessionResponseDto(session);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SessionResponseDto> getAllSessions() {
        log.info("SessionServiceImpl :: getAllSessions() :: fetching :: all sessions");
        
        List<Session> sessions = sessionRepository.findAll();
        log.info("SessionServiceImpl :: getAllSessions() :: mapping :: {} sessions found", sessions.size());
        
        List<SessionResponseDto> responseList = sessions.stream()
                .map(MapperUtil::toSessionResponseDto)
                .toList();
        
        log.info("SessionServiceImpl :: getAllSessions() :: completed :: {} session DTOs mapped", responseList.size());
        return responseList;
    }

    @Override
    @Transactional(readOnly = true)
    public List<SessionResponseDto> getSessionsByBatchId(UUID batchId) {
        log.info("SessionServiceImpl :: getSessionsByBatchId() :: fetching :: sessions for batch ID: {}", batchId);
        
        // Validate batch exists
        if (!batchRepository.existsById(batchId)) {
            log.error("SessionServiceImpl :: getSessionsByBatchId() :: batch_not_found :: batch ID: {}", batchId);
            throw new ResourceNotFoundException("Batch", "id", batchId);
        }

        List<Session> sessions = sessionRepository.findByBatchIdOrderBySessionDateAsc(batchId);
        log.info("SessionServiceImpl :: getSessionsByBatchId() :: mapping :: {} sessions found for batch", sessions.size());
        
        List<SessionResponseDto> responseList = sessions.stream()
                .map(MapperUtil::toSessionResponseDto)
                .toList();
        
        log.info("SessionServiceImpl :: getSessionsByBatchId() :: completed :: {} session DTOs mapped", responseList.size());
        return responseList;
    }

    @Override
    @Transactional
    public SessionResponseDto updateSession(UUID id, SessionRequestDto sessionRequestDto) {
        log.info("SessionServiceImpl :: updateSession() :: updating :: session with ID: {} to topic: {}", id, sessionRequestDto.getTopic());
        
        Session existingSession = sessionRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("SessionServiceImpl :: updateSession() :: not_found :: session with ID: {}", id);
                    return new ResourceNotFoundException("Session", "id", id);
                });

        // Validate batch exists
        Batch batch = batchRepository.findById(sessionRequestDto.getBatchId())
                .orElseThrow(() -> {
                    log.error("SessionServiceImpl :: updateSession() :: batch_not_found :: batch ID: {}", sessionRequestDto.getBatchId());
                    return new ResourceNotFoundException("Batch", "id", sessionRequestDto.getBatchId());
                });

        log.debug("SessionServiceImpl :: updateSession() :: updating_fields :: session: {}", existingSession.getTopic());
        existingSession.setSessionDate(sessionRequestDto.getSessionDate());
        existingSession.setTopic(sessionRequestDto.getTopic());
        existingSession.setInstructorName(sessionRequestDto.getInstructorName());
        existingSession.setBatch(batch);

        log.info("SessionServiceImpl :: updateSession() :: saving :: updated session");
        Session updatedSession = sessionRepository.save(existingSession);
        
        log.info("SessionServiceImpl :: updateSession() :: completed :: session updated with ID: {}", updatedSession.getId());
        return MapperUtil.toSessionResponseDto(updatedSession);
    }

    @Override
    @Transactional
    public void deleteSession(UUID id) {
        log.info("SessionServiceImpl :: deleteSession() :: deleting :: session with ID: {}", id);
        
        Session session = sessionRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("SessionServiceImpl :: deleteSession() :: not_found :: session with ID: {}", id);
                    return new ResourceNotFoundException("Session", "id", id);
                });

        log.debug("SessionServiceImpl :: deleteSession() :: removing :: session: {}", session.getTopic());
        sessionRepository.delete(session);
        log.info("SessionServiceImpl :: deleteSession() :: completed :: session deleted with ID: {}", id);
    }
}