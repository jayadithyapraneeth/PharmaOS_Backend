package com.springboot.pharmaos.pharmaos_backend.service;

import com.springboot.pharmaos.pharmaos_backend.dto.UserDTO;
import com.springboot.pharmaos.pharmaos_backend.entity.UserDetails;
import com.springboot.pharmaos.pharmaos_backend.repository.UserDetailsRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class UserService {

    private final UserDetailsRepository userRepository;

    public UserService(UserDetailsRepository userRepository) {
        this.userRepository = userRepository;
    }

    public Optional<UserDTO> getUserProfile(Integer userId) {
        return userRepository.findById(userId)
                .map(u -> new UserDTO(u.getUserid(), u.getFullname(), u.getEmailid(), u.getPhoneno(), u.getRole(), u.getAccountstatus()));
    }

    public Optional<UserDetails> findByEmail(String email) {
        return userRepository.findByEmailid(email);
    }

    @Transactional
    public UserDetails registerUser(UserDetails userDetails) {
        if (userRepository.findByEmailid(userDetails.getEmailid()).isPresent()) {
            throw new IllegalArgumentException("Email already registered: " + userDetails.getEmailid());
        }
        if (userRepository.findByPhoneno(userDetails.getPhoneno()).isPresent()) {
            throw new IllegalArgumentException("Phone number already registered: " + userDetails.getPhoneno());
        }
        return userRepository.save(userDetails);
    }
}