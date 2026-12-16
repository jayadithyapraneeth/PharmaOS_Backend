package com.springboot.pharmaos.pharmaos_backend.controller;

import com.springboot.pharmaos.pharmaos_backend.dto.LoginDTO;
import com.springboot.pharmaos.pharmaos_backend.dto.TokenResponseDTO;
import com.springboot.pharmaos.pharmaos_backend.entity.UserDetails;
import com.springboot.pharmaos.pharmaos_backend.service.AuthService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/pharmaos1/auth")
public class AuthController {//Auth controller (meant for authentication) is different from User controller(meant for managing user details)

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<UserDetails> register(@RequestBody UserDetails userDetails) {
        UserDetails registeredUser = authService.register(userDetails);
        return ResponseEntity.status(HttpStatus.CREATED).body(registeredUser);
    }

    @PostMapping("/login")
    public ResponseEntity<TokenResponseDTO> login(
            @RequestBody LoginDTO loginDTO,
            @RequestHeader(value = "User-Agent", required = false) String deviceInfo) {
        TokenResponseDTO tokenResponse = authService.login(loginDTO, deviceInfo);
        return ResponseEntity.ok(tokenResponse);
    }

    @PostMapping("/refresh")
    public ResponseEntity<TokenResponseDTO> refreshToken(
            @RequestBody Map<String, String> requestBody,
            @RequestHeader(value = "User-Agent", required = false) String deviceInfo) {
        String rawRefreshToken = requestBody.get("refreshToken");
        if (rawRefreshToken == null) {
            return ResponseEntity.badRequest().build();
        }
        TokenResponseDTO tokenResponse = authService.refreshAccessToken(rawRefreshToken, deviceInfo);
        return ResponseEntity.ok(tokenResponse);
    }
}

