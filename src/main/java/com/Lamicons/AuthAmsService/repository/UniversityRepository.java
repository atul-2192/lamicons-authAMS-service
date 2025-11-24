package com.Lamicons.AuthAmsService.repository;

import com.Lamicons.AuthAmsService.entity.University;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository interface for University entity operations.
 * Provides data access methods for university management.
 */
@Repository
public interface UniversityRepository extends JpaRepository<University, UUID> {

    /**
     * Find university by code
     */
    Optional<University> findByCode(String code);

    /**
     * Find all active universities
     */
    List<University> findByIsActiveTrue();

    /**
     * Check if university exists by code
     */
    boolean existsByCode(String code);

    /**
     * Find universities by name containing keyword (case insensitive)
     */
    List<University> findByUniversityNameContainingIgnoreCase(String name);

    /**
     * Find active universities by name containing keyword
     */
    @Query("SELECT u FROM University u WHERE u.isActive = true AND LOWER(u.universityName) LIKE LOWER(CONCAT('%', :name, '%'))")
    List<University> findActiveUniversitiesByNameContaining(@Param("name") String name);

    /**
     * Count active universities
     */
    long countByIsActiveTrue();

    /**
     * Find universities ordered by creation date (most recent first)
     * TODO: Update when proper University-Course-Batch relationship is established
     */
    @Query("SELECT u FROM University u WHERE u.isActive = true ORDER BY u.createdAt DESC")
    List<University> findUniversitiesOrderByBatchCount();
}