package com.springboot.pharmaos.pharmaos_backend.service;

import com.springboot.pharmaos.pharmaos_backend.dto.LegalDocumentVerificationDTO;
import com.springboot.pharmaos.pharmaos_backend.dto.LoginDTO;
import com.springboot.pharmaos.pharmaos_backend.dto.PasswordResetRequestDTO;
import com.springboot.pharmaos.pharmaos_backend.dto.UserDTO;
import com.springboot.pharmaos.pharmaos_backend.entity.DocumentVerificationStatus;
import com.springboot.pharmaos.pharmaos_backend.entity.UserDetails;
import com.springboot.pharmaos.pharmaos_backend.repository.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }
//
//    public Optional<UserDTO> getUserProfile(String userId) {
//        return userRepository.findById(userId)
//                .map(u -> new UserDTO(u.getUserid(), u.getFullname(), u.getEmailid(), u.getPhoneno(), u.getRole(), u.getAccountstatus()));
//    }

    public List<UserDTO> getAllUsers() {
        return userRepository.findAll().stream()
                .map(u -> new UserDTO(u.getUserid(), u.getFullname(), u.getEmailid(), u.getPhoneno(), u.getRole(), u.getAccountstatus()))
                .toList();
    }

    public Optional<UserDTO> getUserProfileByIdentifier(String identifier) {
        return findUserByIdentifier(identifier)
                .map(u -> new UserDTO(u.getUserid(), u.getFullname(), u.getEmailid(), u.getPhoneno(), u.getRole(), u.getAccountstatus()));
    }

    public Optional<UserDetails> findByEmail(String email) {
        return userRepository.findByEmailid(email);
    }

    public Optional<UserDetails> findUserByIdentifier(String identifier) {
        if (identifier == null || identifier.trim().isEmpty()) {
            return Optional.empty();
        }
        String cleanId = identifier.trim();

        if (cleanId.contains("@")) {
            return userRepository.findByEmailid(cleanId);
        }

        try {
            Integer numericId = Integer.parseInt(cleanId);
            Optional<UserDetails> userById = userRepository.findById(numericId);
            if (userById.isPresent()) {
                return userById;
            }
        } catch (NumberFormatException ignored) {
        }

        Optional<UserDetails> userByPhone = userRepository.findByPhoneno(cleanId);
        if (userByPhone.isPresent()) {
            return userByPhone;
        }

        return userRepository.findByEmailid(cleanId);
    }

    public boolean authenticateUser(LoginDTO loginDTO) {
        if (loginDTO == null || loginDTO.userId() == null || loginDTO.passwordHash() == null) {
            return false;
        }

        Optional<UserDetails> userOpt = findUserByIdentifier(loginDTO.userId());
        if (userOpt.isEmpty()) {
            return false;
        }

        UserDetails user = userOpt.get();

        if (user.getAccountstatus() != null && "INACTIVE".equalsIgnoreCase(user.getAccountstatus())) {
            return false;
        }

        if (loginDTO.role() != null && !loginDTO.role().trim().isEmpty()) {
            if (user.getRole() == null || !user.getRole().name().equalsIgnoreCase(loginDTO.role().trim())) {
                return false;
            }
        }

        String rawPassword = loginDTO.passwordHash();
        String storedPassword = user.getPasswordHash();

        if (storedPassword == null) {
            return false;
        }

        // Support both BCrypt encrypted passwords and legacy plain-text passwords
        return passwordEncoder.matches(rawPassword, storedPassword) || rawPassword.equals(storedPassword);
    }

    @Transactional
    public UserDetails registerUser(UserDetails userDetails) {
        if (userDetails.getEmailid() != null && userRepository.findByEmailid(userDetails.getEmailid()).isPresent()) {
            throw new IllegalArgumentException("Email already registered: " + userDetails.getEmailid());
        }
        if (userDetails.getPhoneno() != null && userRepository.findByPhoneno(userDetails.getPhoneno()).isPresent()) {
            throw new IllegalArgumentException("Phone number already registered: " + userDetails.getPhoneno());
        }

        if (userDetails.getPasswordHash() != null && !userDetails.getPasswordHash().trim().isEmpty()) {
            userDetails.setPasswordHash(passwordEncoder.encode(userDetails.getPasswordHash()));
        }

        if (userDetails.getAccountstatus() == null || userDetails.getAccountstatus().trim().isEmpty()) {
            userDetails.setAccountstatus("ACTIVE");
        }

        return userRepository.saveAndFlush(userDetails);
    }

    @Transactional
    public UserDetails updateUserProfile(int userId, UserDetails updatedInfo) {
        UserDetails existing = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + userId));

        if (updatedInfo.getFullname() != null && !updatedInfo.getFullname().trim().isEmpty()) {
            existing.setFullname(updatedInfo.getFullname());
        }
        if (updatedInfo.getPhoneno() != null && !updatedInfo.getPhoneno().trim().isEmpty()) {
            existing.setPhoneno(updatedInfo.getPhoneno());
        }
        if (updatedInfo.getAccountstatus() != null && !updatedInfo.getAccountstatus().trim().isEmpty()) {
            existing.setAccountstatus(updatedInfo.getAccountstatus());
        }
        if (updatedInfo.getRole() != null) {
            existing.setRole(updatedInfo.getRole());
        }
        if (updatedInfo.getPasswordHash() != null && !updatedInfo.getPasswordHash().trim().isEmpty()) {
            existing.setPasswordHash(passwordEncoder.encode(updatedInfo.getPasswordHash()));
        }

        return userRepository.save(existing);
    }

    @Transactional
    public boolean resetPassword(PasswordResetRequestDTO resetRequest) {
        if (resetRequest == null || resetRequest.email() == null || resetRequest.newPassword() == null) {
            return false;
        }

        Optional<UserDetails> userOpt = userRepository.findByEmailid(resetRequest.email());
        if (userOpt.isEmpty()) {
            return false;
        }

        UserDetails user = userOpt.get();

        if (resetRequest.oldPassword() != null && !resetRequest.oldPassword().isEmpty()) {
            boolean matches = passwordEncoder.matches(resetRequest.oldPassword(), user.getPasswordHash())
                    || resetRequest.oldPassword().equals(user.getPasswordHash());
            if (!matches) {
                return false;
            }
        }

        user.setPasswordHash(passwordEncoder.encode(resetRequest.newPassword()));
        userRepository.save(user);
        return true;
    }

    public ResponseEntity<DocumentVerificationStatus> verifyLegalDocumentsM(LegalDocumentVerificationDTO documents) {
        return ResponseEntity.ok(DocumentVerificationStatus.PENDING);
    }

    public ResponseEntity<DocumentVerificationStatus> verifyLegalDocumentsB(LegalDocumentVerificationDTO documents) {
        return ResponseEntity.ok(DocumentVerificationStatus.PENDING);
    }

    public ResponseEntity<DocumentVerificationStatus> verifyLegalDocumentsS(LegalDocumentVerificationDTO documents) {
        return ResponseEntity.ok(DocumentVerificationStatus.PENDING);
    }

    public ResponseEntity<DocumentVerificationStatus> trackDocumentVerificationProgress(String userId) {
        return ResponseEntity.ok(DocumentVerificationStatus.PENDING);
    }
}
