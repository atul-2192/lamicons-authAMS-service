package com.Lamicons.AuthAmsService.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Coordinator entity representing coordinator-specific information.
 * Contains management details for users with COORDINATOR role.
 */
@Entity
@Table(name = "coordinators")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Coordinator {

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

    @Column(name = "responsibilities", columnDefinition = "TEXT")
    private String responsibilities;

    @Column(name = "phone", length = 20)
    private String phone;

    @Column(name = "designation", length = 100)
    private String designation;

    @Column(name = "office_location", length = 100)
    private String officeLocation;

    @Column(name = "experience_years")
    private Integer experienceYears;

    @Column(name = "managed_departments", length = 500)
    private String managedDepartments;

    @Column(name = "reporting_level", length = 50)
    private String reportingLevel;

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

    // One-to-many relationship with batches managed by this coordinator
    @OneToMany(mappedBy = "coordinator", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Batch> managedBatches;

    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        if (this.isActive == null) {
            this.isActive = true;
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
     * Helper method to check if coordinator is available for assignment
     */
    public boolean isAvailableForAssignment() {
        return isActive != null && isActive;
    }

    /**
     * Helper method to check if coordinator manages a specific department
     */
    public boolean managesDepartment(String department) {
        return managedDepartments != null && 
               managedDepartments.toLowerCase().contains(department.toLowerCase());
    }
}