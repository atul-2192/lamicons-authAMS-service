package com.Lamicons.AuthAmsService.repository;

import com.Lamicons.AuthAmsService.entity.OtpToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository interface for OtpToken entity operations.
 * Provides data access methods for OTP token management.
 */
@Repository
public interface OtpTokenRepository extends JpaRepository<OtpToken, UUID> {

    /**
     * Find OTP token by email and university ID
     */
    Optional<OtpToken> findByEmailAndUniversityId(String email, String universityId);

    /**
     * Find valid (non-verified, non-expired) OTP token by email and university ID
     */
    @Query("SELECT ot FROM OtpToken ot WHERE ot.email = :email AND ot.universityId = :universityId AND ot.verified = false AND ot.expiresAt > :now ORDER BY ot.createdAt DESC")
    Optional<OtpToken> findValidToken(@Param("email") String email, 
                                     @Param("universityId") String universityId, 
                                     @Param("now") LocalDateTime now);

    /**
     * Find latest OTP token by email and university ID
     */
    @Query("SELECT ot FROM OtpToken ot WHERE ot.email = :email AND ot.universityId = :universityId ORDER BY ot.createdAt DESC")
    Optional<OtpToken> findLatestToken(@Param("email") String email, @Param("universityId") String universityId);

    /**
     * Delete expired OTP tokens
     */
    @Modifying
    @Transactional
    @Query("DELETE FROM OtpToken ot WHERE ot.expiresAt < :now")
    void deleteExpiredTokens(@Param("now") LocalDateTime now);

    /**
     * Delete verified OTP tokens older than specified date
     */
    @Modifying
    @Transactional
    @Query("DELETE FROM OtpToken ot WHERE ot.verified = true AND ot.createdAt < :cutoffDate")
    void deleteOldVerifiedTokens(@Param("cutoffDate") LocalDateTime cutoffDate);

    /**
     * Mark all previous tokens as verified for email and university ID
     */
    @Modifying
    @Transactional
    @Query("UPDATE OtpToken ot SET ot.verified = true WHERE ot.email = :email AND ot.universityId = :universityId")
    void markPreviousTokensAsVerified(@Param("email") String email, @Param("universityId") String universityId);
}