package com.Lamicons.AuthAmsService.repository;

import com.Lamicons.AuthAmsService.entity.Admin;
import com.Lamicons.AuthAmsService.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository interface for Admin entity operations.
 * Provides data access methods for admin management.
 */
@Repository
public interface AdminRepository extends JpaRepository<Admin, UUID> {

    /**
     * Find admin by employee ID
     */
    Optional<Admin> findByEmployeeId(String employeeId);

    /**
     * Find admin by user
     */
    Optional<Admin> findByUser(User user);

    /**
     * Find admin by user ID
     */
    Optional<Admin> findByUserId(UUID userId);

    /**
     * Find admins by department
     */
    List<Admin> findByDepartment(String department);

    /**
     * Find admins by department and active status
     */
    List<Admin> findByDepartmentAndIsActive(String department, Boolean isActive);

    /**
     * Find active admins
     */
    List<Admin> findByIsActive(Boolean isActive);

    /**
     * Find super admins
     */
    List<Admin> findByIsSuperAdmin(Boolean isSuperAdmin);

    /**
     * Find active super admins
     */
    List<Admin> findByIsSuperAdminAndIsActive(Boolean isSuperAdmin, Boolean isActive);

    /**
     * Find admins by access level
     */
    List<Admin> findByAccessLevel(Admin.AccessLevel accessLevel);

    /**
     * Find admins by access level and active status
     */
    List<Admin> findByAccessLevelAndIsActive(Admin.AccessLevel accessLevel, Boolean isActive);

    /**
     * Find admins by name containing keyword
     */
    List<Admin> findByNameContainingIgnoreCase(String name);

    /**
     * Check if admin exists by employee ID
     */
    boolean existsByEmployeeId(String employeeId);

    /**
     * Check if admin exists by user
     */
    boolean existsByUser(User user);

    /**
     * Find admins who manage specific departments
     */
    @Query("SELECT a FROM Admin a WHERE a.isActive = true AND (a.isSuperAdmin = true OR LOWER(a.managedDepartments) LIKE LOWER(CONCAT('%', :department, '%')))")
    List<Admin> findAdminsWhoCanManageDepartment(@Param("department") String department);

    /**
     * Find admins with specific permissions
     */
    @Query("SELECT a FROM Admin a WHERE a.isActive = true AND (a.isSuperAdmin = true OR LOWER(a.permissions) LIKE LOWER(CONCAT('%', :permission, '%')))")
    List<Admin> findAdminsWithPermission(@Param("permission") String permission);

    /**
     * Count active admins by access level
     */
    long countByAccessLevelAndIsActive(Admin.AccessLevel accessLevel, Boolean isActive);
}