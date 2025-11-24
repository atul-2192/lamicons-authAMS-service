package com.Lamicons.AuthAmsService.repository;

import com.Lamicons.AuthAmsService.entity.Instructor;
import com.Lamicons.AuthAmsService.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository interface for Instructor entity operations.
 * Provides data access methods for instructor management.
 */
@Repository
public interface InstructorRepository extends JpaRepository<Instructor, UUID> {

    /**
     * Find instructor by employee ID
     */
    Optional<Instructor> findByEmployeeId(String employeeId);

    /**
     * Find instructor by user
     */
    Optional<Instructor> findByUser(User user);

    /**
     * Find instructor by user ID
     */
    Optional<Instructor> findByUserId(UUID userId);

    /**
     * Find instructors by department
     */
    List<Instructor> findByDepartment(String department);

    /**
     * Find instructors by department and active status
     */
    List<Instructor> findByDepartmentAndIsActive(String department, Boolean isActive);

    /**
     * Find active instructors
     */
    List<Instructor> findByIsActive(Boolean isActive);

    /**
     * Find instructors by specialization containing keyword
     */
    List<Instructor> findBySpecializationContainingIgnoreCase(String specialization);

    /**
     * Find instructors by name containing keyword
     */
    List<Instructor> findByNameContainingIgnoreCase(String name);

    /**
     * Check if instructor exists by employee ID
     */
    boolean existsByEmployeeId(String employeeId);

    /**
     * Check if instructor exists by user
     */
    boolean existsByUser(User user);

    /**
     * Custom query to find instructors with courses count
     */
    @Query("SELECT i FROM Instructor i LEFT JOIN i.courses c WHERE i.isActive = true GROUP BY i.id ORDER BY COUNT(c) ASC")
    List<Instructor> findActiveInstructorsOrderByCoursesCount();

    /**
     * Find instructors available for new course assignment
     */
    @Query("SELECT i FROM Instructor i WHERE i.isActive = true AND SIZE(i.courses) < :maxCourses")
    List<Instructor> findAvailableInstructors(@Param("maxCourses") int maxCourses);
}