package com.springboot.pharmaos.pharmaos_backend.controller;

import com.springboot.pharmaos.pharmaos_backend.dto.UserDTO;
import com.springboot.pharmaos.pharmaos_backend.entity.UserDetails;
import com.springboot.pharmaos.pharmaos_backend.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/pharmaos1/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/{userId}")
    public ResponseEntity<UserDTO> getUserProfile(@PathVariable("userId") Integer userId) {
        return userService.getUserProfile(userId)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping("/register")
    public ResponseEntity<UserDetails> registerUser(@RequestBody UserDetails userDetails) {
        UserDetails registeredUser = userService.registerUser(userDetails);
        return ResponseEntity.status(HttpStatus.CREATED).body(registeredUser);
    }
}