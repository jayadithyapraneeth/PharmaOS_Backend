package com.springboot.pharmaos.pharmaos_backend.dto;

import com.springboot.pharmaos.pharmaos_backend.entity.UserRole;

public record UserDTO(
        Integer userid,
        String fullname,
        String emailid,
        String phoneno,

        UserRole role,

        String accountstatus
){}
