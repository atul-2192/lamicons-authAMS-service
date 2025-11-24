package com.Lamicons.AuthAmsService.entity.enums;

/**
 * Status enum for user account states.
 * Manages the lifecycle of user accounts from onboarding to active use.
 */
public enum Status {
    /**
     * User has been created but hasn't completed verification
     */
    ONBOARDED,
    
    /**
     * User has verified email/OTP and can fully use the system
     */
    ACTIVE,
    
    /**
     * User account has been deactivated
     */
    INACTIVE,
    
    /**
     * User account has been suspended
     */
    SUSPENDED
}