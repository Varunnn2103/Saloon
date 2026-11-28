package com.varun.Service;

import com.varun.DTO.AuthResponse;
import com.varun.DTO.CreateUserRequest;
import com.varun.DTO.CreateOwnerRequest;
import com.varun.DTO.LoginRequest;
import com.varun.DTO.UserResponse;
import com.varun.Model.User;
import com.varun.Model.Role;
import com.varun.Repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final UserService userService;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenService jwtTokenService;

    public AuthResponse signup(CreateUserRequest request) {
        return createUser(request, Role.CUSTOMER);
    }

    public AuthResponse createOwner(CreateOwnerRequest request) {
        return createUser(request, Role.OWNER);
    }

    private AuthResponse createUser(CreateUserRequest request, Role role) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Username is already in use");
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email is already in use");
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(request.getPassword());
        user.setFullName(request.getFullName());
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setRole(role);
        user.setActive(true);
        return createAuthResponse(userRepository.save(user));
    }

    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid username or password"));
        if (!user.isActive()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid username or password");
        }

        String storedPassword = user.getPassword();
        boolean passwordMatches = passwordEncoder.matches(request.getPassword(), storedPassword);
        if (!passwordMatches && !storedPassword.startsWith("$2") && storedPassword.equals(request.getPassword())) {
            user.setPassword(passwordEncoder.encode(request.getPassword()));
            user = userRepository.save(user);
            passwordMatches = true;
        }
        if (!passwordMatches) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid username or password");
        }
        return createAuthResponse(user);
    }

    private AuthResponse createAuthResponse(User user) {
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
        return new AuthResponse(jwtTokenService.issueToken(user), "Bearer", response);
    }
}
