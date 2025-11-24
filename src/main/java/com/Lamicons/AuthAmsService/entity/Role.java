package com.Lamicons.AuthAmsService.entity;

/**
 * Enum representing user roles in the Academic Management System.
 * Defines the different types of users and their access levels.
 */
public enum Role {
    /**
     * Student role - has access to their own data and course materials
     */
    STUDENT,
    
    /**
     * Instructor role - can manage courses, sessions, and assessments
     */
    INSTRUCTOR,
    
    /**
     * Coordinator role - can manage batches, enrollments, and reports
     */
    COORDINATOR,
    
    /**
     * Administrator role - has full system access
     */
    ADMIN
}