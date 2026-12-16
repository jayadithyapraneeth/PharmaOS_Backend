package com.springboot.pharmaos.pharmaos_backend.service;

import com.springboot.pharmaos.pharmaos_backend.entity.DocumentVerificationStatus;
import com.springboot.pharmaos.pharmaos_backend.entity.UserDetails;
import com.springboot.pharmaos.pharmaos_backend.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;

@Service
@Transactional
public class AdminService {//this class is to serve admin operations, not for regular end users (manufacturers, stockists, and brands)

    private final UserRepository userRepository;

    public AdminService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public List<UserDetails> getPendingApprovals() {
        return userRepository.findAll().stream()
                .filter(u -> "PENDING_VERIFICATION".equalsIgnoreCase(u.getAccountstatus()) ||
                        "PENDING".equalsIgnoreCase(u.getDocumentverificationstatus()))
                .toList();
    }

    public UserDetails approveUserAccount(String userId, String reviewerId, String comments) {
        UserDetails user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + userId));
        UserDetails reviewer = userRepository.findById(reviewerId).orElse(null);

        user.setAccountstatus("ACTIVE");
        user.setDocumentverificationstatus("APPROVED");
        user.setReviewedBy(reviewer);
        user.setReviewedAt(OffsetDateTime.now());
        user.setReviewerComments(comments != null ? comments : "Account approved by administrator.");

        return userRepository.save(user);
    }

    public UserDetails rejectUserAccount(String userId, String reviewerId, String comments) {
        UserDetails user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + userId));
        UserDetails reviewer = userRepository.findById(reviewerId).orElse(null);

        user.setAccountstatus("REJECTED");
        user.setDocumentverificationstatus("REJECTED");
        user.setReviewedBy(reviewer);
        user.setReviewedAt(OffsetDateTime.now());
        user.setReviewerComments(comments != null ? comments : "Account documentation rejected.");

        return userRepository.save(user);
    }

    // Independent Document Status Update
    public UserDetails updateVerificationStatusOnly(String userId, DocumentVerificationStatus status, String comments) {
        UserDetails user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));

        user.setDocumentverificationstatus(status.name());
        user.setReviewerComments(comments);

        return userRepository.save(user);
    }
}
