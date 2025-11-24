package com.Lamicons.AuthAmsService.repository;

import com.Lamicons.AuthAmsService.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

/**
 * Repository interface for User entity operations.
 * Provides data access methods for user management.
 */
@Repository
public interface UserRepository extends JpaRepository<User, UUID> {

    /**
     * Find user by email
     */
    Optional<User> findByEmail(String email);

    /**
     * Find user by university ID
     */
    Optional<User> findByUniversityId(String universityId);

    /**
     * Find user by email and university ID
     */
    Optional<User> findByEmailAndUniversityId(String email, String universityId);

    /**
     * Check if user exists by email
     */
    boolean existsByEmail(String email);

    /**
     * Check if user exists by university ID
     */
    boolean existsByUniversityId(String universityId);

    /**
     * Find enabled users by email
     */
    Optional<User> findByEmailAndEnabledTrue(String email);

    /**
     * Find user with student profile by email
     */
    @Query("SELECT u FROM User u LEFT JOIN FETCH u.student WHERE u.email = :email")
    Optional<User> findByEmailWithStudent(@Param("email") String email);
}