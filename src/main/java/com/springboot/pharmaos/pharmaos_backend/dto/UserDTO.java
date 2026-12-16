package com.springboot.pharmaos.pharmaos_backend.dto;

import com.springboot.pharmaos.pharmaos_backend.entity.UserRole;

public record UserDTO(
        String userid,
        String fullname,
        String emailid,
        String phoneno,

        UserRole role,

        String accountstatus,

        String documentverificationstatus,
        String licensenumber,
        String documentUrl
){}
