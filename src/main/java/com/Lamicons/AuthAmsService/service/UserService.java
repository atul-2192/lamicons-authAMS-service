package com.Lamicons.AuthAmsService.service;

import com.Lamicons.AuthAmsService.entity.Profile;
import com.Lamicons.AuthAmsService.entity.Role;
import com.Lamicons.AuthAmsService.entity.User;
import com.Lamicons.AuthAmsService.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Set;

/**
 * Service for managing user operations in OTP authentication module.
 * Handles user creation, profile management, and user retrieval.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {
    
    private final UserRepository userRepository;
    private final ProfileService profileService;
    
    /**
     * Find user by email
     * 
     * @param email the user email
     * @return optional user
     */
    public Optional<User> findByEmail(String email) {
        log.debug("UserService :: findByEmail() :: Finding user by email: {}", email);
        
        try {
            Optional<User> user = userRepository.findByEmail(email);
            
            if (user.isPresent()) {
                log.debug("UserService :: findByEmail() :: User found for email: {}", email);
            } else {
                log.debug("UserService :: findByEmail() :: No user found for email: {}", email);
            }
            
            return user;
            
        } catch (Exception e) {
            log.error("UserService :: findByEmail() :: Error finding user by email: {} - Error: {}", 
                     email, e.getMessage(), e);
            return Optional.empty();
        }
    }
    
    /**
     * Create a new user with default profile
     * 
     * @param email the user email
     * @param name the user's full name
     * @param universityId the university ID (optional)
     * @param role the user's role
     * @return created user with profile
     */
    @Transactional
    public User createUserWithProfile(String email, String name, String universityId, Role role) {
        log.info("UserService :: createUserWithProfile() :: Creating user with email: {}, role: {}", 
                email, role);
        
        try {
            // Check if user already exists
            Optional<User> existingUser = findByEmail(email);
            if (existingUser.isPresent()) {
                log.info("UserService :: createUserWithProfile() :: User already exists for email: {}", email);
                return existingUser.get();
            }
            
            // Create new user
            User user = User.builder()
                    .email(email)
                    .universityId(universityId)
                    .enabled(true) // User is enabled after successful OTP verification
                    .roles(Set.of(role))
                    .createdAt(LocalDateTime.now())
                    .updatedAt(LocalDateTime.now())
                    .build();
            
            // Save user
            User savedUser = userRepository.save(user);
            log.info("UserService :: createUserWithProfile() :: User created successfully with ID: {}", 
                    savedUser.getId());
            
            // Create default profile for the user
            Profile profile = profileService.createProfile(savedUser, name, universityId, role);
            log.info("UserService :: createUserWithProfile() :: Profile created successfully with ID: {}", 
                    profile.getId());
            
            return savedUser;
            
        } catch (Exception e) {
            log.error("UserService :: createUserWithProfile() :: Failed to create user with email: {} - Error: {}", 
                     email, e.getMessage(), e);
            throw new RuntimeException("Failed to create user", e);
        }
    }
    
    /**
     * Get user's active profile
     * 
     * @param user the user
     * @return active profile
     */
    public Profile getActiveProfile(User user) {
        log.debug("UserService :: getActiveProfile() :: Getting active profile for user: {}", user.getEmail());
        
        try {
            Profile profile = profileService.getActiveProfileByUser(user);
            
            if (profile != null) {
                log.debug("UserService :: getActiveProfile() :: Active profile found: {}", profile.getId());
            } else {
                log.warn("UserService :: getActiveProfile() :: No active profile found for user: {}", user.getEmail());
            }
            
            return profile;
            
        } catch (Exception e) {
            log.error("UserService :: getActiveProfile() :: Error getting active profile for user: {} - Error: {}", 
                     user.getEmail(), e.getMessage(), e);
            throw new RuntimeException("Failed to get active profile", e);
        }
    }
    
    /**
     * Enable user account after successful OTP verification
     * 
     * @param user the user to enable
     * @return updated user
     */
    @Transactional
    public User enableUser(User user) {
        log.info("UserService :: enableUser() :: Enabling user: {}", user.getEmail());
        
        try {
            user.setEnabled(true);
            user.setUpdatedAt(LocalDateTime.now());
            
            User savedUser = userRepository.save(user);
            log.info("UserService :: enableUser() :: User enabled successfully: {}", user.getEmail());
            
            return savedUser;
            
        } catch (Exception e) {
            log.error("UserService :: enableUser() :: Failed to enable user: {} - Error: {}", 
                     user.getEmail(), e.getMessage(), e);
            throw new RuntimeException("Failed to enable user", e);
        }
    }
    
    /**
     * Check if user exists by email
     * 
     * @param email the email to check
     * @return true if user exists
     */
    public boolean existsByEmail(String email) {
        log.debug("UserService :: existsByEmail() :: Checking if user exists with email: {}", email);
        
        try {
            boolean exists = userRepository.existsByEmail(email);
            log.debug("UserService :: existsByEmail() :: User exists: {} for email: {}", exists, email);
            return exists;
            
        } catch (Exception e) {
            log.error("UserService :: existsByEmail() :: Error checking user existence for email: {} - Error: {}", 
                     email, e.getMessage(), e);
            return false;
        }
    }
    
    /**
     * Update user's last login timestamp
     * 
     * @param user the user
     */
    @Transactional
    public void updateLastLogin(User user) {
        log.debug("UserService :: updateLastLogin() :: Updating last login for user: {}", user.getEmail());
        
        try {
            user.setUpdatedAt(LocalDateTime.now());
            userRepository.save(user);
            
            log.debug("UserService :: updateLastLogin() :: Last login updated for user: {}", user.getEmail());
            
        } catch (Exception e) {
            log.error("UserService :: updateLastLogin() :: Failed to update last login for user: {} - Error: {}", 
                     user.getEmail(), e.getMessage(), e);
            // Don't throw exception as this is not critical
        }
    }
}