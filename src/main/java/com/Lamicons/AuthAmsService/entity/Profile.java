package com.Lamicons.AuthAmsService.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Profile entity representing user profile information linked to roles.
 * Each user can have multiple profiles for different roles.
 */
@Entity
@Table(name = "profiles", indexes = {
    @Index(name = "idx_profile_user", columnList = "user_id"),
    @Index(name = "idx_profile_role", columnList = "role"),
    @Index(name = "idx_profile_active", columnList = "is_active")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Profile {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @NotNull(message = "User is required")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @NotBlank(message = "Name is required")
    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "university_id", length = 50)
    private String universityId;

    @Enumerated(EnumType.STRING)
    @NotNull(message = "Role is required")
    @Column(name = "role", nullable = false, length = 20)
    private Role role;

    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private Boolean isActive = true;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    /**
     * Business method to activate profile
     */
    public void activate() {
        this.isActive = true;
    }

    /**
     * Business method to deactivate profile
     */
    public void deactivate() {
        this.isActive = false;
    }

    /**
     * Check if this profile belongs to a student role
     */
    public boolean isStudentRole() {
        return Role.STUDENT.equals(this.role);
    }

    /**
     * Check if this profile has admin privileges
     */
    public boolean hasAdminPrivileges() {
        return Role.ADMIN.equals(this.role) || Role.COORDINATOR.equals(this.role);
    }
}