package com.springboot.pharmaos.pharmaos_backend.controller;

import com.springboot.pharmaos.pharmaos_backend.dto.LegalDocumentVerificationDTO;
import com.springboot.pharmaos.pharmaos_backend.dto.LoginDTO;
import com.springboot.pharmaos.pharmaos_backend.dto.PasswordResetRequestDTO;
import com.springboot.pharmaos.pharmaos_backend.dto.UserDTO;
import com.springboot.pharmaos.pharmaos_backend.entity.DocumentVerificationStatus;
import com.springboot.pharmaos.pharmaos_backend.entity.UserDetails;
import com.springboot.pharmaos.pharmaos_backend.entity.UserRole;
import com.springboot.pharmaos.pharmaos_backend.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/pharmaos1/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/login")
    public ResponseEntity<UserDTO> login(@RequestBody LoginDTO loginDTO) {
        if (userService.authenticateUser(loginDTO)) {
            return userService.getUserProfileByIdentifier(loginDTO.userId())
                    .map(ResponseEntity::ok)
                    .orElseGet(() -> ResponseEntity.notFound().build());
        }
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
    }

    @GetMapping("/profile/{userId}")
    public ResponseEntity<UserDTO> getUserProfile(@PathVariable("userId") String userId) {
        return userService.getUserProfileByIdentifier(userId)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/{userId}")
    public ResponseEntity<UserDTO> getUserById(@PathVariable("userId") Integer userId) {
        return userService.getUserProfile(userId)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@RequestBody UserDetails userDetails) {
        try {
            UserDetails registeredUser = userService.registerUser(userDetails);
            return ResponseEntity.status(HttpStatus.CREATED).body(registeredUser);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", e.getMessage(), "status", 400));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", e.getMessage() != null ? e.getMessage() : e.toString(), "status", 500));
        }
    }

    @PatchMapping("/profile/{userId}")
    public ResponseEntity<UserDetails> updateUserProfile(@PathVariable("userId") String userId, @RequestBody UserDetails updatedInfo) {
        int resolvedId = userService.findUserByIdentifier(userId)
                .map(UserDetails::getUserid)
                .orElseGet(() -> Integer.parseInt(userId));
        return ResponseEntity.ok(userService.updateUserProfile(resolvedId, updatedInfo));
    }

    @PostMapping("/password-reset")
    public ResponseEntity<String> passwordReset(@RequestBody PasswordResetRequestDTO resetRequest) {
        boolean success = userService.resetPassword(resetRequest);
        if (success) {
            return ResponseEntity.ok("Password reset successfully.");
        }
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Invalid credentials or email.");
    }

    // Role-specific document submission endpoints
    @PostMapping("/msubmitdocuments")
    public ResponseEntity<DocumentVerificationStatus> mSubmitLegalDocuments(@RequestBody LegalDocumentVerificationDTO documents) {
        return userService.verifyLegalDocumentsM(documents);
    }

    @PostMapping("/bsubmitdocuments")
    public ResponseEntity<DocumentVerificationStatus> bSubmitLegalDocuments(@RequestBody LegalDocumentVerificationDTO documents) {
        return userService.verifyLegalDocumentsB(documents);
    }

    @PostMapping("/ssubmitdocuments")
    public ResponseEntity<DocumentVerificationStatus> sSubmitLegalDocuments(@RequestBody LegalDocumentVerificationDTO documents) {
        return userService.verifyLegalDocumentsS(documents);
    }

    @GetMapping("/trackDocumentVerification/{role}")
    public ResponseEntity<DocumentVerificationStatus> getDocumentVerificationStatus(@PathVariable("role") UserRole role) {
        String userId = "userID";
        return userService.trackDocumentVerificationProgress(userId);
    }

    // --- Browser-Friendly Test Endpoints ---

    @GetMapping("/test/ping")
    public ResponseEntity<Map<String, String>> ping() {
        return ResponseEntity.ok(Map.of("status", "UP", "message", "PharmaOS Backend Auth Service is running!"));
    }

    @GetMapping("/all")
    public ResponseEntity<List<UserDTO>> getAllUsers() {
        return ResponseEntity.ok(userService.getAllUsers());
    }

    @GetMapping("/test/login")
    public ResponseEntity<?> testLoginInBrowser(
            @RequestParam("userId") String userId,
            @RequestParam("password") String password,
            @RequestParam(value = "role", required = false) String role) {
        LoginDTO loginDTO = new LoginDTO(userId, password, role);
        if (userService.authenticateUser(loginDTO)) {
            return userService.getUserProfileByIdentifier(userId)
                    .map(ResponseEntity::ok)
                    .orElseGet(() -> ResponseEntity.notFound().build());
        }
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("error", "Invalid credentials", "status", 401));
    }

}
