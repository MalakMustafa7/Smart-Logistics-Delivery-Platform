package com.example.smartlogistics.dto;

import com.example.smartlogistics.enums.Role;

public record CustomerRegistrationResponse (
        Long userId,
        String name,
        String email,
        Role role
){
}
