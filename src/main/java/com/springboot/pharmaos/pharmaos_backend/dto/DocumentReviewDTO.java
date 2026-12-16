package com.springboot.pharmaos.pharmaos_backend.dto;

import com.springboot.pharmaos.pharmaos_backend.entity.DocumentVerificationStatus;

//it is specifically used by administrator
public record DocumentReviewDTO(
        String userId,
        String reviewerId,
        DocumentVerificationStatus status,
        String reviewerComments
) {}
