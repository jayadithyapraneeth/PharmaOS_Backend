package com.springboot.pharmaos.pharmaos_backend.controller;

import com.springboot.pharmaos.pharmaos_backend.dto.DocumentReviewDTO;
import com.springboot.pharmaos.pharmaos_backend.entity.UserDetails;
import com.springboot.pharmaos.pharmaos_backend.service.AdminService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pharmaos1/admin")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/pending-approvals")
    public ResponseEntity<List<UserDetails>> getPendingApprovals() {
        return ResponseEntity.ok(adminService.getPendingApprovals());
    }

    @PostMapping("/users/{userId}/approve")
    public ResponseEntity<UserDetails> approveUser(
            @PathVariable("userId") String userId,
            @RequestBody DocumentReviewDTO reviewDTO) {
        UserDetails updatedUser = adminService.approveUserAccount(userId, reviewDTO.reviewerId(), reviewDTO.reviewerComments());
        return ResponseEntity.ok(updatedUser);
    }

    @PostMapping("/users/{userId}/reject")
    public ResponseEntity<UserDetails> rejectUser(
            @PathVariable("userId") String userId,
            @RequestBody DocumentReviewDTO reviewDTO) {
        UserDetails updatedUser = adminService.rejectUserAccount(userId, reviewDTO.reviewerId(), reviewDTO.reviewerComments());
        return ResponseEntity.ok(updatedUser);
    }

    @PatchMapping("/users/{userId}/document-status")
    public ResponseEntity<UserDetails> updateDocumentStatus(
            @PathVariable("userId") String userId,
            @RequestBody DocumentReviewDTO reviewDTO) {
        UserDetails updatedUser = adminService.updateVerificationStatusOnly(userId, reviewDTO.status(), reviewDTO.reviewerComments());
        return ResponseEntity.ok(updatedUser);
    }
}
