package com.varun.DTO;

import lombok.Data;
import com.varun.Model.Role;

import java.time.LocalDateTime;

@Data
public class UserResponse {

    private long id;
    private String username;
    private String fullName;
    private String email;
    private String phone;
    private Role role;
    private boolean isActive;
    private LocalDateTime createAt;
    private LocalDateTime updateAt;
}
