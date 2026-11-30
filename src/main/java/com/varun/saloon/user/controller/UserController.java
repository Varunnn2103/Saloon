package com.varun.saloon.user.controller;

import com.varun.saloon.user.dto.*;
import com.varun.saloon.user.model.User;
import com.varun.saloon.user.service.AuthService;
import com.varun.saloon.user.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.parameters.P;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class        UserController {

    private final UserService userService;
    private final AuthService authService;

    @PostMapping("/api/auth/signup")
    public ResponseEntity<AuthResponse> signup(@RequestBody @Valid CreateUserRequest request) {
        return new ResponseEntity<>(authService.signup(request), HttpStatus.CREATED);
    }

    @PostMapping("/api/auth/login")
    public ResponseEntity<AuthResponse> login(@RequestBody @Valid LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/api/admin/owners")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserResponse> createOwner(@RequestBody @Valid CreateOwnerRequest request) {
        return new ResponseEntity<>(authService.createOwner(request).getUser(), HttpStatus.CREATED);
    }

    @PostMapping("/api/users")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserResponse> createUser(@RequestBody @Valid CreateUserRequest request) {
        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(request.getPassword());
        user.setFullName(request.getFullName());
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());

        User createdUser = userService.createUser(user);
        return new ResponseEntity<>(toResponse(createdUser), HttpStatus.CREATED);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/api/users")
    public ResponseEntity<List<UserResponse>> getUsers() {
        List<User> users = userService.getAllUsers();
        return new ResponseEntity<>(users.stream().map(this::toResponse).toList(), HttpStatus.OK);
    }

    @GetMapping("/api/users/{userid}")
    @PreAuthorize("hasRole('ADMIN') or authentication.name == #id.toString()")
    public ResponseEntity<UserResponse> getUserById(@PathVariable("userid") @P("id") Long id) throws Exception {
        User user = userService.getUserById(id);
        return new ResponseEntity<>(toResponse(user), HttpStatus.OK);
    }

    @PutMapping("/api/users/profile")
    public ResponseEntity<UserResponse> updateCurrentProfile(
            @RequestBody @Valid UpdateUserRequest request,
            Authentication authentication
    ) throws Exception {
        Long currentUserId = Long.valueOf(authentication.getName());
        User updatedUser = userService.updateProfile(currentUserId, request);
        return ResponseEntity.ok(toResponse(updatedUser));
    }

    @PutMapping("/api/users/{id}")
    @PreAuthorize("hasRole('ADMIN') or authentication.name == #id.toString()")
    public ResponseEntity<UserResponse> updateUser(
            @RequestBody @Valid UpdateUserRequest request,
            @PathVariable @P("id") Long id
    ) throws Exception {
        User updatedUser = userService.updateProfile(id, request);
        return ResponseEntity.ok(toResponse(updatedUser));
    }

    @DeleteMapping("/api/users/{id}")
    @PreAuthorize("hasRole('ADMIN') or authentication.name == #id.toString()")
    public ResponseEntity<String> deleteById(@PathVariable @P("id") Long id) throws Exception {
        userService.deleteUser(id);
        return new ResponseEntity<>("User deactivated successfully", HttpStatus.ACCEPTED);
    }

    private UserResponse toResponse(User user) {
        UserResponse response = new UserResponse();
        response.setId(user.getId());
        response.setUsername(user.getUsername());
        response.setFullName(user.getFullName());
        response.setEmail(user.getEmail());
        response.setPhone(user.getPhone());
        response.setRole(user.getRole());
        response.setActive(user.isActive());
        response.setCreateAt(user.getCreateAt());
        response.setUpdateAt(user.getUpdateAt());
        return response;
    }
}
