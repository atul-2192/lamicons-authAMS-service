package com.Lamicons.AuthAmsService.repository;

import com.Lamicons.AuthAmsService.entity.Profile;
import com.Lamicons.AuthAmsService.entity.Role;
import com.Lamicons.AuthAmsService.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository interface for Profile entity operations.
 * Provides data access methods for user profile management in OTP authentication module.
 */
@Repository
public interface ProfileRepository extends JpaRepository<Profile, UUID> {

    /**
     * Find all profiles for a user
     * 
     * @param user the user
     * @return list of user's profiles
     */
    List<Profile> findByUser(User user);

    /**
     * Find active profiles for a user
     * 
     * @param user the user
     * @return list of user's active profiles
     */
    List<Profile> findByUserAndIsActiveTrue(User user);

    /**
     * Find profile by user and role
     * 
     * @param user the user
     * @param role the role
     * @return optional profile
     */
    Optional<Profile> findByUserAndRole(User user, Role role);

    /**
     * Find active profile by user and role
     * 
     * @param user the user
     * @param role the role
     * @return optional active profile
     */
    Optional<Profile> findByUserAndRoleAndIsActiveTrue(User user, Role role);

    /**
     * Check if user has an active profile with specific role
     * 
     * @param user the user
     * @param role the role
     * @return true if active profile exists
     */
    boolean existsByUserAndRoleAndIsActiveTrue(User user, Role role);

    /**
     * Find profiles by role
     * 
     * @param role the role
     * @return list of profiles with the role
     */
    List<Profile> findByRole(Role role);

    /**
     * Find active profiles by role
     * 
     * @param role the role
     * @return list of active profiles with the role
     */
    List<Profile> findByRoleAndIsActiveTrue(Role role);

    /**
     * Find profile by university ID
     * 
     * @param universityId the university ID
     * @return optional profile
     */
    Optional<Profile> findByUniversityId(String universityId);

    /**
     * Find profiles by university ID pattern
     * 
     * @param universityIdPattern the university ID pattern
     * @return list of profiles matching the pattern
     */
    @Query("SELECT p FROM Profile p WHERE p.universityId LIKE %:pattern%")
    List<Profile> findByUniversityIdContaining(@Param("pattern") String universityIdPattern);

    /**
     * Count profiles by role
     * 
     * @param role the role
     * @return count of profiles with the role
     */
    long countByRole(Role role);

    /**
     * Count active profiles by role
     * 
     * @param role the role
     * @return count of active profiles with the role
     */
    long countByRoleAndIsActiveTrue(Role role);

    /**
     * Find profiles by name containing (case insensitive)
     * 
     * @param name the name pattern
     * @return list of profiles with matching names
     */
    @Query("SELECT p FROM Profile p WHERE LOWER(p.name) LIKE LOWER(CONCAT('%', :name, '%'))")
    List<Profile> findByNameContainingIgnoreCase(@Param("name") String name);
}