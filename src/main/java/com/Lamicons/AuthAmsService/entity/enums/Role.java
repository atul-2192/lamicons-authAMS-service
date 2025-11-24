package com.Lamicons.AuthAmsService.entity.enums;

/**
 * Role enum for different user types in the system.
 * Defines access levels and permissions for users.
 */
public enum Role {
    /**
     * Administrative users with full system access
     */
    ADMIN,
    
    /**
     * Student users with limited access to their own data
     */
    STUDENT,
    
    /**
     * Instructor users who can manage courses and sessions
     */
    INSTRUCTOR,
    
    /**
     * Coordinator users who manage batches and student operations
     */
    COORDINATOR
}