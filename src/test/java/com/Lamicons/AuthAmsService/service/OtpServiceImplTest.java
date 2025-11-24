package com.Lamicons.AuthAmsService.service;

import com.Lamicons.AuthAmsService.entity.OtpToken;
import com.Lamicons.AuthAmsService.exception.OtpException;
import com.Lamicons.AuthAmsService.impl.OtpServiceImpl;
import com.Lamicons.AuthAmsService.repository.OtpTokenRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for OtpService implementation.
 * Tests OTP generation, verification, and edge cases.
 */
@ExtendWith(MockitoExtension.class)
class OtpServiceImplTest {

    @Mock
    private OtpTokenRepository otpTokenRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private OtpServiceImpl otpService;

    private final String testEmail = "student@university.edu";
    private final String testUniversityId = "STU001";
    private final String testOtp = "123456";
    private final String hashedOtp = "hashedOtp";

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(otpService, "otpExpiryMinutes", 5);
        ReflectionTestUtils.setField(otpService, "otpLength", 6);
    }

    @Test
    void generateOtp_ShouldCreateAndSaveOtpToken() {
        // Arrange
        when(passwordEncoder.encode(anyString())).thenReturn(hashedOtp);
        when(otpTokenRepository.save(any(OtpToken.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        OtpToken result = otpService.generateOtp(testEmail, testUniversityId);

        // Assert
        assertNotNull(result);
        assertEquals(testEmail, result.getEmail());
        assertEquals(testUniversityId, result.getUniversityId());
        assertEquals(hashedOtp, result.getOtpHash());
        assertFalse(result.getVerified());
        assertTrue(result.getExpiresAt().isAfter(LocalDateTime.now()));

        verify(otpTokenRepository).markPreviousTokensAsVerified(testEmail, testUniversityId);
        verify(otpTokenRepository).save(any(OtpToken.class));
        verify(passwordEncoder).encode(anyString());
    }

    @Test
    void verifyOtp_WithValidOtp_ShouldReturnVerifiedToken() {
        // Arrange
        OtpToken otpToken = OtpToken.builder()
                .email(testEmail)
                .universityId(testUniversityId)
                .otpHash(hashedOtp)
                .expiresAt(LocalDateTime.now().plusMinutes(5))
                .verified(false)
                .build();

        when(otpTokenRepository.findValidToken(eq(testEmail), eq(testUniversityId), any(LocalDateTime.class)))
                .thenReturn(Optional.of(otpToken));
        when(passwordEncoder.matches(testOtp, hashedOtp)).thenReturn(true);
        when(otpTokenRepository.save(any(OtpToken.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        OtpToken result = otpService.verifyOtp(testEmail, testUniversityId, testOtp);

        // Assert
        assertNotNull(result);
        assertTrue(result.getVerified());
        verify(otpTokenRepository).findValidToken(eq(testEmail), eq(testUniversityId), any(LocalDateTime.class));
        verify(passwordEncoder).matches(testOtp, hashedOtp);
        verify(otpTokenRepository).save(otpToken);
    }

    @Test
    void verifyOtp_WithInvalidOtp_ShouldThrowException() {
        // Arrange
        OtpToken otpToken = OtpToken.builder()
                .email(testEmail)
                .universityId(testUniversityId)
                .otpHash(hashedOtp)
                .expiresAt(LocalDateTime.now().plusMinutes(5))
                .verified(false)
                .build();

        when(otpTokenRepository.findValidToken(eq(testEmail), eq(testUniversityId), any(LocalDateTime.class)))
                .thenReturn(Optional.of(otpToken));
        when(passwordEncoder.matches(testOtp, hashedOtp)).thenReturn(false);

        // Act & Assert
        assertThrows(OtpException.InvalidOtpException.class, 
                () -> otpService.verifyOtp(testEmail, testUniversityId, testOtp));
        
        verify(passwordEncoder).matches(testOtp, hashedOtp);
        verify(otpTokenRepository, never()).save(any(OtpToken.class));
    }

    @Test
    void verifyOtp_WithExpiredOtp_ShouldThrowException() {
        // Arrange
        when(otpTokenRepository.findValidToken(eq(testEmail), eq(testUniversityId), any(LocalDateTime.class)))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(OtpException.OtpExpiredException.class, 
                () -> otpService.verifyOtp(testEmail, testUniversityId, testOtp));
        
        verify(otpTokenRepository).findValidToken(eq(testEmail), eq(testUniversityId), any(LocalDateTime.class));
        verify(passwordEncoder, never()).matches(anyString(), anyString());
    }

    @Test
    void cleanupExpiredTokens_ShouldCallRepositoryMethods() {
        // Act
        otpService.cleanupExpiredTokens();

        // Assert
        verify(otpTokenRepository).deleteExpiredTokens(any(LocalDateTime.class));
        verify(otpTokenRepository).deleteOldVerifiedTokens(any(LocalDateTime.class));
    }
}