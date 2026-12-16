package com.springboot.pharmaos.pharmaos_backend.service;

import com.springboot.pharmaos.pharmaos_backend.dto.LoginDTO;
import com.springboot.pharmaos.pharmaos_backend.dto.TokenResponseDTO;
import com.springboot.pharmaos.pharmaos_backend.entity.RefreshToken;
import com.springboot.pharmaos.pharmaos_backend.entity.UserDetails;
import com.springboot.pharmaos.pharmaos_backend.entity.UserRole;
import com.springboot.pharmaos.pharmaos_backend.repository.RefreshTokenRepository;
import com.springboot.pharmaos.pharmaos_backend.repository.UserRepository;
import com.springboot.pharmaos.pharmaos_backend.security.JwtUtil;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.time.Year;
import java.util.UUID;

@Service
@Transactional
public class AuthService {

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthService(UserRepository userRepository,
                       RefreshTokenRepository refreshTokenRepository,
                       PasswordEncoder passwordEncoder,
                       JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    // Step 4: Registration
    public UserDetails register(UserDetails userDetails) {
        if (userRepository.findByEmailid(userDetails.getEmailid()).isPresent()) {
            throw new IllegalArgumentException("Email already registered: " + userDetails.getEmailid());
        }
        if (userRepository.findByPhoneno(userDetails.getPhoneno()).isPresent()) {
            throw new IllegalArgumentException("Phone number already registered: " + userDetails.getPhoneno());
        }

        // Security Guard: Prevent administrative role or ACTIVE status self-assignment
        if (userDetails.getRole() == UserRole.ADMINISTRATOR) {
            throw new IllegalArgumentException("Administrator registration is not permitted.");
        }

        // Generate backend-controlled alphanumeric ID (e.g., USR_2026_9A8B7C)
        String prefix = switch (userDetails.getRole()) {
            case MANUFACTURER -> "MFG";
            case BRAND -> "BRD";
            case STOCKIST -> "STK";
            default -> "USR";
        };
        String generatedId = prefix + "_" + Year.now().getValue() + "_" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();

        userDetails.setUserid(generatedId);
        userDetails.setPasswordHash(passwordEncoder.encode(userDetails.getPasswordHash())); // BCrypt Hash
        userDetails.setAccountstatus("PENDING_VERIFICATION");
        userDetails.setDocumentverificationstatus("PENDING");

        return userRepository.save(userDetails);
    }

    // Step 5: Authentication & Token Issuance
    public TokenResponseDTO login(LoginDTO loginDTO, String deviceInfo) {
        UserDetails user = userRepository.findByEmailid(loginDTO.emailId())
                .or(() -> userRepository.findById(loginDTO.userId()))
                .orElseThrow(() -> new IllegalArgumentException("Invalid email/ID or password"));

        if (!passwordEncoder.matches(loginDTO.passwordHash(), user.getPasswordHash())) {
            throw new IllegalArgumentException("Invalid email/ID or password");
        }

        // Generate Access & Refresh Tokens
        String accessToken = jwtUtil.generateAccessToken(user.getUserid(), user.getRole(), user.getAccountstatus());
        String rawRefreshToken = jwtUtil.generateRefreshToken();

        // Persist Hashed Refresh Token
        RefreshToken refreshTokenEntity = new RefreshToken();
        refreshTokenEntity.setUser(user);
        refreshTokenEntity.setTokenHash(jwtUtil.hashToken(rawRefreshToken));
        refreshTokenEntity.setDeviceInfo(deviceInfo != null ? deviceInfo : "Android Client");
        refreshTokenEntity.setIsRevoked(false);
        refreshTokenEntity.setExpiresAt(OffsetDateTime.now().plusDays(60)); // 60 Days Validity

        refreshTokenRepository.save(refreshTokenEntity);

        return new TokenResponseDTO(
                accessToken,
                rawRefreshToken,
                "Bearer",
                jwtUtil.getAccessTokenExpirationMs() / 1000
        );
    }

    // Step 5: Refresh Token Rotation/Renewal
    public TokenResponseDTO refreshAccessToken(String rawRefreshToken, String deviceInfo) {
        String tokenHash = jwtUtil.hashToken(rawRefreshToken);

        RefreshToken storedToken = refreshTokenRepository.findByTokenHash(tokenHash)
                .orElseThrow(() -> new IllegalArgumentException("Invalid refresh token"));

        if (storedToken.getIsRevoked() || storedToken.getExpiresAt().isBefore(OffsetDateTime.now())) {
            throw new IllegalStateException("Refresh token is expired or revoked. Please login again.");
        }

        // Token Rotation: Revoke current token and generate a new pair
        storedToken.setIsRevoked(true);
        refreshTokenRepository.save(storedToken);

        UserDetails user = storedToken.getUser();
        String newAccessToken = jwtUtil.generateAccessToken(user.getUserid(), user.getRole(), user.getAccountstatus());
        String newRawRefreshToken = jwtUtil.generateRefreshToken();

        RefreshToken newTokenEntity = new RefreshToken();
        newTokenEntity.setUser(user);
        newTokenEntity.setTokenHash(jwtUtil.hashToken(newRawRefreshToken));
        newTokenEntity.setDeviceInfo(deviceInfo != null ? deviceInfo : "Android Client");
        newTokenEntity.setIsRevoked(false);
        newTokenEntity.setExpiresAt(OffsetDateTime.now().plusDays(60));

        refreshTokenRepository.save(newTokenEntity);

        return new TokenResponseDTO(
                newAccessToken,
                newRawRefreshToken,
                "Bearer",
                jwtUtil.getAccessTokenExpirationMs() / 1000
        );
    }
}
