package com.Lamicons.AuthAmsService.repository;

import com.Lamicons.AuthAmsService.entity.Coordinator;
import com.Lamicons.AuthAmsService.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository interface for Coordinator entity operations.
 * Provides data access methods for coordinator management.
 */
@Repository
public interface CoordinatorRepository extends JpaRepository<Coordinator, UUID> {

    /**
     * Find coordinator by employee ID
     */
    Optional<Coordinator> findByEmployeeId(String employeeId);

    /**
     * Find coordinator by user
     */
    Optional<Coordinator> findByUser(User user);

    /**
     * Find coordinator by user ID
     */
    Optional<Coordinator> findByUserId(UUID userId);

    /**
     * Find coordinators by department
     */
    List<Coordinator> findByDepartment(String department);

    /**
     * Find coordinators by department and active status
     */
    List<Coordinator> findByDepartmentAndIsActive(String department, Boolean isActive);

    /**
     * Find active coordinators
     */
    List<Coordinator> findByIsActive(Boolean isActive);

    /**
     * Find coordinators by name containing keyword
     */
    List<Coordinator> findByNameContainingIgnoreCase(String name);

    /**
     * Find coordinators by reporting level
     */
    List<Coordinator> findByReportingLevel(String reportingLevel);

    /**
     * Check if coordinator exists by employee ID
     */
    boolean existsByEmployeeId(String employeeId);

    /**
     * Check if coordinator exists by user
     */
    boolean existsByUser(User user);

    /**
     * Find coordinators who manage specific departments
     */
    @Query("SELECT c FROM Coordinator c WHERE c.isActive = true AND LOWER(c.managedDepartments) LIKE LOWER(CONCAT('%', :department, '%'))")
    List<Coordinator> findByManagedDepartmentsContaining(@Param("department") String department);

    /**
     * Custom query to find coordinators with batch count
     */
    @Query("SELECT c FROM Coordinator c LEFT JOIN c.managedBatches b WHERE c.isActive = true GROUP BY c.id ORDER BY COUNT(b) ASC")
    List<Coordinator> findActiveCoordinatorsOrderByBatchCount();

    /**
     * Find coordinators available for new batch assignment
     */
    @Query("SELECT c FROM Coordinator c WHERE c.isActive = true AND SIZE(c.managedBatches) < :maxBatches")
    List<Coordinator> findAvailableCoordinators(@Param("maxBatches") int maxBatches);
}