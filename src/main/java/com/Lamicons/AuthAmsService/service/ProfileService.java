package com.Lamicons.AuthAmsService.service;

import com.Lamicons.AuthAmsService.entity.Profile;
import com.Lamicons.AuthAmsService.entity.Role;
import com.Lamicons.AuthAmsService.entity.User;
import com.Lamicons.AuthAmsService.repository.ProfileRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Service for managing user profiles in OTP authentication module.
 * Handles profile creation, activation, and retrieval.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ProfileService {
    
    private final ProfileRepository profileRepository;
    
    /**
     * Create a new profile for a user
     * 
     * @param user the user to create profile for
     * @param name the profile name
     * @param universityId the university ID
     * @param role the profile role
     * @return created profile
     */
    @Transactional
    public Profile createProfile(User user, String name, String universityId, Role role) {
        log.info("ProfileService :: createProfile() :: Creating profile for user: {}, role: {}", 
                user.getEmail(), role);
        
        try {
            // Create new profile
            Profile profile = Profile.builder()
                    .user(user)
                    .name(name)
                    .universityId(universityId)
                    .role(role)
                    .isActive(true) // Profile is active by default after successful registration
                    .createdAt(LocalDateTime.now())
                    .updatedAt(LocalDateTime.now())
                    .build();
            
            // Save profile
            Profile savedProfile = profileRepository.save(profile);
            log.info("ProfileService :: createProfile() :: Profile created successfully with ID: {}", 
                    savedProfile.getId());
            
            return savedProfile;
            
        } catch (Exception e) {
            log.error("ProfileService :: createProfile() :: Failed to create profile for user: {} - Error: {}", 
                     user.getEmail(), e.getMessage(), e);
            throw new RuntimeException("Failed to create profile", e);
        }
    }
    
    /**
     * Get active profile for a user
     * 
     * @param user the user
     * @return active profile or null if not found
     */
    public Profile getActiveProfileByUser(User user) {
        log.debug("ProfileService :: getActiveProfileByUser() :: Getting active profile for user: {}", 
                user.getEmail());
        
        try {
            List<Profile> activeProfiles = profileRepository.findByUserAndIsActiveTrue(user);
            
            if (activeProfiles.isEmpty()) {
                log.warn("ProfileService :: getActiveProfileByUser() :: No active profile found for user: {}", 
                        user.getEmail());
                return null;
            }
            
            if (activeProfiles.size() > 1) {
                log.warn("ProfileService :: getActiveProfileByUser() :: Multiple active profiles found for user: {}, returning first one", 
                        user.getEmail());
            }
            
            Profile profile = activeProfiles.get(0);
            log.debug("ProfileService :: getActiveProfileByUser() :: Active profile found: {}", profile.getId());
            
            return profile;
            
        } catch (Exception e) {
            log.error("ProfileService :: getActiveProfileByUser() :: Error getting active profile for user: {} - Error: {}", 
                     user.getEmail(), e.getMessage(), e);
            return null;
        }
    }
    
    /**
     * Get profile by ID
     * 
     * @param profileId the profile ID
     * @return profile or null if not found
     */
    public Profile getProfileById(UUID profileId) {
        log.debug("ProfileService :: getProfileById() :: Getting profile by ID: {}", profileId);
        
        try {
            return profileRepository.findById(profileId).orElse(null);
        } catch (Exception e) {
            log.error("ProfileService :: getProfileById() :: Error getting profile by ID: {} - Error: {}", 
                     profileId, e.getMessage(), e);
            return null;
        }
    }
    
    /**
     * Activate profile
     * 
     * @param profile the profile to activate
     * @return updated profile
     */
    @Transactional
    public Profile activateProfile(Profile profile) {
        log.info("ProfileService :: activateProfile() :: Activating profile: {}", profile.getId());
        
        try {
            profile.activate();
            Profile savedProfile = profileRepository.save(profile);
            
            log.info("ProfileService :: activateProfile() :: Profile activated successfully: {}", profile.getId());
            return savedProfile;
            
        } catch (Exception e) {
            log.error("ProfileService :: activateProfile() :: Failed to activate profile: {} - Error: {}", 
                     profile.getId(), e.getMessage(), e);
            throw new RuntimeException("Failed to activate profile", e);
        }
    }
    
    /**
     * Deactivate profile
     * 
     * @param profile the profile to deactivate
     * @return updated profile
     */
    @Transactional
    public Profile deactivateProfile(Profile profile) {
        log.info("ProfileService :: deactivateProfile() :: Deactivating profile: {}", profile.getId());
        
        try {
            profile.deactivate();
            Profile savedProfile = profileRepository.save(profile);
            
            log.info("ProfileService :: deactivateProfile() :: Profile deactivated successfully: {}", profile.getId());
            return savedProfile;
            
        } catch (Exception e) {
            log.error("ProfileService :: deactivateProfile() :: Failed to deactivate profile: {} - Error: {}", 
                     profile.getId(), e.getMessage(), e);
            throw new RuntimeException("Failed to deactivate profile", e);
        }
    }
    
    /**
     * Get all profiles for a user
     * 
     * @param user the user
     * @return list of user's profiles
     */
    public List<Profile> getProfilesByUser(User user) {
        log.debug("ProfileService :: getProfilesByUser() :: Getting all profiles for user: {}", user.getEmail());
        
        try {
            return profileRepository.findByUser(user);
        } catch (Exception e) {
            log.error("ProfileService :: getProfilesByUser() :: Error getting profiles for user: {} - Error: {}", 
                     user.getEmail(), e.getMessage(), e);
            return List.of();
        }
    }
}