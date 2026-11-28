package com.varun.saloon.user.dto;

import com.varun.saloon.user.model.Role;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class UserResponse {
    private Long id;
    private String username;
    private String fullName;
    private String email;
    private String phone;
    private Role role;
    private boolean isActive;
    private LocalDateTime createAt;
    private LocalDateTime updateAt;
}
