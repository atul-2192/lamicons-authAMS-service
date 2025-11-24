package com.Lamicons.AuthAmsService.impl;

import com.Lamicons.AuthAmsService.dto.request.CreateAdminRequestDTO;
import com.Lamicons.AuthAmsService.dto.request.CreateStaffAccountRequestDTO;
import com.Lamicons.AuthAmsService.dto.request.OtpRequestDTO;
import com.Lamicons.AuthAmsService.dto.request.OtpVerificationRequestDTO;
import com.Lamicons.AuthAmsService.dto.request.RefreshTokenRequestDTO;
import com.Lamicons.AuthAmsService.dto.response.AuthResponseDTO;
import com.Lamicons.AuthAmsService.entity.*;
import com.Lamicons.AuthAmsService.exception.AuthenticationException;
import com.Lamicons.AuthAmsService.exception.BadRequestException;
import com.Lamicons.AuthAmsService.exception.ResourceNotFoundException;
import com.Lamicons.AuthAmsService.repository.AdminRepository;
import com.Lamicons.AuthAmsService.repository.CoordinatorRepository;
import com.Lamicons.AuthAmsService.repository.InstructorRepository;
import com.Lamicons.AuthAmsService.repository.RefreshTokenRepository;
import com.Lamicons.AuthAmsService.repository.StudentRepository;
import com.Lamicons.AuthAmsService.repository.UserRepository;
import com.Lamicons.AuthAmsService.service.AuthService;
import com.Lamicons.AuthAmsService.service.OtpService;
import com.Lamicons.AuthAmsService.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Set;
import java.util.UUID;

/**
 * Implementation of AuthService for authentication operations.
 * Handles the complete authentication flow with OTP verification.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AuthServiceImpl implements AuthService {

    private final OtpService otpService;
    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final InstructorRepository instructorRepository;
    private final CoordinatorRepository coordinatorRepository;
    private final AdminRepository adminRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final JwtUtil jwtUtil;

    @Override
    @Transactional
    public AuthResponseDTO createAdminAccount(CreateAdminRequestDTO request) {
        log.info("Creating admin account for email: {}", request.getEmail());

        // Check if user already exists
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("User with this email already exists");
        }

        // Create admin user
        User adminUser = User.builder()
                .email(request.getEmail())
                .universityId(request.getUniversityId())
                .enabled(true)
                .roles(Set.of(Role.ADMIN))
                .build();

        User savedUser = userRepository.save(adminUser);

        // Create admin profile entity
        Admin admin = Admin.builder()
                .employeeId(request.getUniversityId()) // Using universityId as employeeId
                .name(request.getName())
                .department("Administration") // Default department
                .phone(null) // No phone provided in DTO
                .accessLevel(Admin.AccessLevel.SYSTEM) // Default to SYSTEM level for new admins
                .user(savedUser)
                .isActive(true)
                .isSuperAdmin(false) // Default to false, can be updated later
                .build();
        
        adminRepository.save(admin);
        log.info("Created admin profile for user: {}", savedUser.getEmail());

        // Generate tokens for immediate login
        String accessToken = jwtUtil.generateAccessToken(
                savedUser.getId(),
                savedUser.getEmail(),
                savedUser.getUniversityId(),
                request.getName(),
                savedUser.getRoles(),
                null // No student ID for admin
        );

        String refreshToken = jwtUtil.generateRefreshToken(savedUser.getId(), savedUser.getEmail());

        // Save refresh token
        RefreshToken refreshTokenEntity = RefreshToken.builder()
                .token(refreshToken)
                .user(savedUser)
                .expiresAt(LocalDateTime.now().plusSeconds(jwtUtil.getRefreshTokenExpirySeconds()))
                .build();
        refreshTokenRepository.save(refreshTokenEntity);

        // Prepare response
        AuthResponseDTO response = AuthResponseDTO.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .accessTokenExpiry(LocalDateTime.now().plusSeconds(jwtUtil.getAccessTokenExpirySeconds()))
                .refreshTokenExpiry(LocalDateTime.now().plusSeconds(jwtUtil.getRefreshTokenExpirySeconds()))
                .userInfo(AuthResponseDTO.UserInfoDTO.builder()
                        .userId(savedUser.getId().toString())
                        .email(savedUser.getEmail())
                        .universityId(savedUser.getUniversityId())
                        .name(request.getName())
                        .role(Role.ADMIN.name())
                        .studentId(null)
                        .build())
                .build();

        log.info("Admin account created successfully for email: {}", request.getEmail());
        return response;
    }

    @Override
    @Transactional
    public AuthResponseDTO createStaffAccount(CreateStaffAccountRequestDTO request) {
        log.info("Creating staff account for email: {} with role: {}", request.getEmail(), request.getRole());

        // Validate role - only INSTRUCTOR and COORDINATOR allowed
        if (request.getRole() != Role.INSTRUCTOR && request.getRole() != Role.COORDINATOR) {
            throw new BadRequestException("Only INSTRUCTOR and COORDINATOR roles are allowed for staff accounts");
        }

        // Check if user already exists
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("User with this email already exists");
        }

        // Create staff user
        User staffUser = User.builder()
                .email(request.getEmail())
                .universityId(request.getUniversityId())
                .enabled(true)
                .roles(Set.of(request.getRole()))
                .build();

        User savedUser = userRepository.save(staffUser);

        // Create role-specific profile entity
        String roleSpecificId = null;
        if (request.getRole() == Role.INSTRUCTOR) {
            Instructor instructor = Instructor.builder()
                    .employeeId(request.getUniversityId()) // Using universityId as employeeId
                    .name(request.getName())
                    .department(request.getDepartment())
                    .phone(request.getPhone())
                    .user(savedUser)
                    .isActive(true)
                    .build();
            
            Instructor savedInstructor = instructorRepository.save(instructor);
            roleSpecificId = savedInstructor.getId().toString();
            log.info("Created instructor profile for user: {}", savedUser.getEmail());
            
        } else if (request.getRole() == Role.COORDINATOR) {
            Coordinator coordinator = Coordinator.builder()
                    .employeeId(request.getUniversityId()) // Using universityId as employeeId
                    .name(request.getName())
                    .department(request.getDepartment())
                    .phone(request.getPhone())
                    .user(savedUser)
                    .isActive(true)
                    .build();
            
            Coordinator savedCoordinator = coordinatorRepository.save(coordinator);
            roleSpecificId = savedCoordinator.getId().toString();
            log.info("Created coordinator profile for user: {}", savedUser.getEmail());
        }

        // Generate tokens for immediate login
        String accessToken = jwtUtil.generateAccessToken(
                savedUser.getId(),
                savedUser.getEmail(),
                savedUser.getUniversityId(),
                request.getName(),
                savedUser.getRoles(),
                null // No student ID for staff
        );

        String refreshToken = jwtUtil.generateRefreshToken(savedUser.getId(), savedUser.getEmail());

        // Save refresh token
        RefreshToken refreshTokenEntity = RefreshToken.builder()
                .token(refreshToken)
                .user(savedUser)
                .expiresAt(LocalDateTime.now().plusSeconds(jwtUtil.getRefreshTokenExpirySeconds()))
                .build();
        refreshTokenRepository.save(refreshTokenEntity);

        // Prepare response
        AuthResponseDTO response = AuthResponseDTO.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .accessTokenExpiry(LocalDateTime.now().plusSeconds(jwtUtil.getAccessTokenExpirySeconds()))
                .refreshTokenExpiry(LocalDateTime.now().plusSeconds(jwtUtil.getRefreshTokenExpirySeconds()))
                .userInfo(AuthResponseDTO.UserInfoDTO.builder()
                        .userId(savedUser.getId().toString())
                        .email(savedUser.getEmail())
                        .universityId(savedUser.getUniversityId())
                        .name(request.getName())
                        .role(request.getRole().name())
                        .studentId(null)
                        .build())
                .build();

        log.info("Staff account created successfully for email: {} with role: {}", request.getEmail(), request.getRole());
        return response;
    }

    @Override
    @Transactional
    public void requestOtp(OtpRequestDTO request) {
        log.info("Processing OTP request for email: {} and universityId: {}", 
                request.getEmail(), request.getUniversityId());

        // Check if student exists with the provided university ID and email
        if (!studentRepository.existsByUniversityIdAndEmail(request.getUniversityId(), request.getEmail())) {
            throw new BadRequestException("No student found with the provided University ID and Email combination");
        }

        // Generate and send OTP
        otpService.generateOtp(request.getEmail(), request.getUniversityId());
        
        log.info("OTP sent successfully to email: {}", request.getEmail());
    }

    @Override
    @Transactional
    public AuthResponseDTO verifyOtp(OtpVerificationRequestDTO request) {
        log.info("Processing OTP verification for email: {} and universityId: {}", 
                request.getEmail(), request.getUniversityId());

        // Verify OTP
        OtpToken verifiedOtp = otpService.verifyOtp(request.getEmail(), request.getUniversityId(), request.getOtp());
        
        // Find or create user
        User user = findOrCreateUser(request.getEmail(), request.getUniversityId());
        
        // Find student profile
        Student student = studentRepository.findByUniversityIdAndEmail(request.getUniversityId(), request.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("Student", "universityId and email", 
                        request.getUniversityId() + " and " + request.getEmail()));

        // Link user to student if not already linked
        if (student.getUser() == null) {
            student.setUser(user);
            studentRepository.save(student);
        }

        // Revoke existing refresh tokens
        refreshTokenRepository.revokeAllTokensForUser(user);

        // Generate tokens
        String accessToken = jwtUtil.generateAccessToken(
                user.getId(),
                user.getEmail(),
                user.getUniversityId(),
                student.getName(),
                user.getRoles(),
                student.getId()
        );

        String refreshToken = jwtUtil.generateRefreshToken(user.getId(), user.getEmail());

        // Save refresh token
        RefreshToken refreshTokenEntity = RefreshToken.builder()
                .token(refreshToken)
                .user(user)
                .expiresAt(LocalDateTime.now().plusSeconds(jwtUtil.getRefreshTokenExpirySeconds()))
                .build();
        refreshTokenRepository.save(refreshTokenEntity);

        // Prepare response
        AuthResponseDTO response = AuthResponseDTO.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .accessTokenExpiry(LocalDateTime.now().plusSeconds(jwtUtil.getAccessTokenExpirySeconds()))
                .refreshTokenExpiry(LocalDateTime.now().plusSeconds(jwtUtil.getRefreshTokenExpirySeconds()))
                .userInfo(AuthResponseDTO.UserInfoDTO.builder()
                        .userId(user.getId().toString())
                        .email(user.getEmail())
                        .universityId(user.getUniversityId())
                        .name(student.getName())
                        .role(user.getRoles().iterator().next().name()) // Primary role
                        .studentId(student.getId().toString())
                        .build())
                .build();

        log.info("Authentication successful for user: {}", user.getEmail());
        return response;
    }

    @Override
    @Transactional
    public AuthResponseDTO refreshToken(RefreshTokenRequestDTO request) {
        log.info("Processing token refresh request");

        // Validate refresh token
        if (!jwtUtil.validateRefreshToken(request.getRefreshToken())) {
            throw new AuthenticationException("Invalid refresh token");
        }

        // Find refresh token in database
        RefreshToken refreshTokenEntity = refreshTokenRepository.findValidToken(
                request.getRefreshToken(), LocalDateTime.now())
                .orElseThrow(() -> new AuthenticationException("Refresh token not found or expired"));

        User user = refreshTokenEntity.getUser();
        Student student = user.getStudent();

        // Generate new access token
        String newAccessToken = jwtUtil.generateAccessToken(
                user.getId(),
                user.getEmail(),
                user.getUniversityId(),
                student != null ? student.getName() : user.getEmail(),
                user.getRoles(),
                student != null ? student.getId() : null
        );

        // Optionally generate new refresh token (rotate refresh tokens)
        String newRefreshToken = jwtUtil.generateRefreshToken(user.getId(), user.getEmail());
        
        // Revoke old refresh token and save new one
        refreshTokenEntity.revoke();
        refreshTokenRepository.save(refreshTokenEntity);

        RefreshToken newRefreshTokenEntity = RefreshToken.builder()
                .token(newRefreshToken)
                .user(user)
                .expiresAt(LocalDateTime.now().plusSeconds(jwtUtil.getRefreshTokenExpirySeconds()))
                .build();
        refreshTokenRepository.save(newRefreshTokenEntity);

        // Prepare response
        AuthResponseDTO response = AuthResponseDTO.builder()
                .accessToken(newAccessToken)
                .refreshToken(newRefreshToken)
                .accessTokenExpiry(LocalDateTime.now().plusSeconds(jwtUtil.getAccessTokenExpirySeconds()))
                .refreshTokenExpiry(LocalDateTime.now().plusSeconds(jwtUtil.getRefreshTokenExpirySeconds()))
                .userInfo(AuthResponseDTO.UserInfoDTO.builder()
                        .userId(user.getId().toString())
                        .email(user.getEmail())
                        .universityId(user.getUniversityId())
                        .name(student != null ? student.getName() : user.getEmail())
                        .role(user.getRoles().iterator().next().name())
                        .studentId(student != null ? student.getId().toString() : null)
                        .build())
                .build();

        log.info("Token refresh successful for user: {}", user.getEmail());
        return response;
    }

    @Override
    @Transactional
    public void revokeAllTokens(String email) {
        log.info("Revoking all tokens for user: {}", email);

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", email));

        refreshTokenRepository.revokeAllTokensForUser(user);
        
        log.info("All tokens revoked for user: {}", email);
    }

    @Override
    @Transactional
    public void cleanupExpiredTokens() {
        log.info("Starting cleanup of expired tokens");

        LocalDateTime now = LocalDateTime.now();
        
        // Cleanup expired refresh tokens
        refreshTokenRepository.deleteExpiredTokens(now);
        
        // Cleanup revoked refresh tokens
        refreshTokenRepository.deleteRevokedTokens();
        
        // Cleanup expired OTP tokens
        otpService.cleanupExpiredTokens();
        
        log.info("Expired tokens cleanup completed");
    }

    /**
     * Find existing user or create a new one
     */
    private User findOrCreateUser(String email, String universityId) {
        return userRepository.findByEmailAndUniversityId(email, universityId)
                .orElseGet(() -> {
                    log.info("Creating new user for email: {} and universityId: {}", email, universityId);
                    
                    User newUser = User.builder()
                            .email(email)
                            .universityId(universityId)
                            .enabled(true)
                            .roles(Set.of(Role.STUDENT)) // Default role for students
                            .build();
                    
                    return userRepository.save(newUser);
                });
    }
}