package com.Lamicons.AuthAmsService.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Admin entity representing administrator-specific information.
 * Contains administrative details for users with ADMIN role.
 */
@Entity
@Table(name = "admins")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Admin {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "employee_id", nullable = false, unique = true, length = 50)
    private String employeeId;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "department", nullable = false, length = 100)
    private String department;

    @Column(name = "phone", length = 20)
    private String phone;

    @Column(name = "designation", length = 100)
    private String designation;

    @Column(name = "office_location", length = 100)
    private String officeLocation;

    @Enumerated(EnumType.STRING)
    @Column(name = "access_level", nullable = false)
    private AccessLevel accessLevel;

    @Column(name = "managed_departments", length = 500)
    private String managedDepartments;

    @Column(name = "permissions", columnDefinition = "TEXT")
    private String permissions;

    @Column(name = "system_role", length = 100)
    private String systemRole;

    @Column(name = "is_super_admin", nullable = false)
    @Builder.Default
    private Boolean isSuperAdmin = false;

    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private Boolean isActive = true;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // One-to-one relationship with User for authentication
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        if (this.isActive == null) {
            this.isActive = true;
        }
        if (this.isSuperAdmin == null) {
            this.isSuperAdmin = false;
        }
    }

    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * Helper method to get full name with designation
     */
    public String getFullNameWithDesignation() {
        return designation != null ? name + " (" + designation + ")" : name;
    }

    /**
     * Helper method to check if admin has permission for specific operation
     */
    public boolean hasPermission(String permission) {
        return isSuperAdmin || 
               (permissions != null && permissions.toLowerCase().contains(permission.toLowerCase()));
    }

    /**
     * Helper method to check if admin manages a specific department
     */
    public boolean managesDepartment(String department) {
        return isSuperAdmin || 
               (managedDepartments != null && 
                managedDepartments.toLowerCase().contains(department.toLowerCase()));
    }

    /**
     * Helper method to check if admin is available for operations
     */
    public boolean isAvailableForOperations() {
        return isActive != null && isActive;
    }

    /**
     * Enum for admin access levels
     */
    public enum AccessLevel {
        DEPARTMENT,    // Can manage specific departments only
        INSTITUTION,   // Can manage institution-wide operations
        SYSTEM,        // Full system access
        LIMITED        // Limited administrative access
    }
}