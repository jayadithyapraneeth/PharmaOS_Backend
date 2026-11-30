package com.springboot.pharmaos.pharmaos_backend.service;

import com.springboot.pharmaos.pharmaos_backend.dto.LoginDTO;
import com.springboot.pharmaos.pharmaos_backend.dto.PasswordResetRequestDTO;
import com.springboot.pharmaos.pharmaos_backend.dto.UserDTO;
import com.springboot.pharmaos.pharmaos_backend.entity.UserDetails;
import com.springboot.pharmaos.pharmaos_backend.entity.UserRole;
import com.springboot.pharmaos.pharmaos_backend.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    private PasswordEncoder passwordEncoder;
    private UserService userService;

    @BeforeEach
    void setUp() {
        passwordEncoder = new BCryptPasswordEncoder();
        userService = new UserService(userRepository, passwordEncoder);
    }

    @Test
    void testRegisterUser_EncodesPassword() {
        UserDetails inputUser = new UserDetails();
        inputUser.setFullname("Test User");
        inputUser.setEmailid("test@pharmaos.com");
        inputUser.setPhoneno("9876543210");
        inputUser.setPasswordHash("mySecretPassword");
        inputUser.setRole(UserRole.STOCKIST);

        when(userRepository.findByEmailid("test@pharmaos.com")).thenReturn(Optional.empty());
        when(userRepository.findByPhoneno("9876543210")).thenReturn(Optional.empty());
        when(userRepository.saveAndFlush(any(UserDetails.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UserDetails registered = userService.registerUser(inputUser);

        assertNotNull(registered);
        assertTrue(passwordEncoder.matches("mySecretPassword", registered.getPasswordHash()), "Password should be hashed with BCrypt");
        assertEquals("ACTIVE", registered.getAccountstatus());
    }

    @Test
    void testAuthenticateUser_SuccessWithEmail() {
        UserDetails user = new UserDetails();
        user.setUserid(1);
        user.setEmailid("test@pharmaos.com");
        user.setPasswordHash(passwordEncoder.encode("correctPass"));
        user.setRole(UserRole.STOCKIST);
        user.setAccountstatus("ACTIVE");

        when(userRepository.findByEmailid("test@pharmaos.com")).thenReturn(Optional.of(user));

        LoginDTO loginDTO = new LoginDTO("test@pharmaos.com", "correctPass", "STOCKIST");
        boolean authResult = userService.authenticateUser(loginDTO);

        assertTrue(authResult, "Authentication should succeed with valid credentials");
    }

    @Test
    void testAuthenticateUser_SuccessWithNumericId() {
        UserDetails user = new UserDetails();
        user.setUserid(5);
        user.setEmailid("iduser@pharmaos.com");
        user.setPasswordHash(passwordEncoder.encode("correctPass"));
        user.setRole(UserRole.MANUFACTURER);
        user.setAccountstatus("ACTIVE");

        when(userRepository.findById(5)).thenReturn(Optional.of(user));

        LoginDTO loginDTO = new LoginDTO("5", "correctPass", null);
        boolean authResult = userService.authenticateUser(loginDTO);

        assertTrue(authResult, "Authentication should succeed with numeric user ID");
    }

    @Test
    void testAuthenticateUser_FailureWrongPassword() {
        UserDetails user = new UserDetails();
        user.setUserid(1);
        user.setEmailid("test@pharmaos.com");
        user.setPasswordHash(passwordEncoder.encode("correctPass"));
        user.setRole(UserRole.STOCKIST);
        user.setAccountstatus("ACTIVE");

        when(userRepository.findByEmailid("test@pharmaos.com")).thenReturn(Optional.of(user));

        LoginDTO loginDTO = new LoginDTO("test@pharmaos.com", "wrongPass", null);
        boolean authResult = userService.authenticateUser(loginDTO);

        assertFalse(authResult, "Authentication should fail with incorrect password");
    }

    @Test
    void testResetPassword_Success() {
        UserDetails user = new UserDetails();
        user.setEmailid("reset@pharmaos.com");
        user.setPasswordHash(passwordEncoder.encode("oldPassword"));

        when(userRepository.findByEmailid("reset@pharmaos.com")).thenReturn(Optional.of(user));
        when(userRepository.save(any(UserDetails.class))).thenAnswer(invocation -> invocation.getArgument(0));

        PasswordResetRequestDTO resetDTO = new PasswordResetRequestDTO("reset@pharmaos.com", "oldPassword", "brandNewPassword");
        boolean result = userService.resetPassword(resetDTO);

        assertTrue(result);
        assertTrue(passwordEncoder.matches("brandNewPassword", user.getPasswordHash()));
    }
}
