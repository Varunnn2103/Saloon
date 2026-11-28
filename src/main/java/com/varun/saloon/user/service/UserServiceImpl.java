package com.varun.saloon.user.service;

import com.varun.saloon.common.exception.CustomException;
import com.varun.saloon.user.dto.UpdateUserRequest;
import com.varun.saloon.user.model.Role;
import com.varun.saloon.user.model.User;
import com.varun.saloon.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @CacheEvict(value = "users", allEntries = true)
    public User createUser(User user) {
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setRole(Role.CUSTOMER);
        return userRepository.save(user);
    }

    @Override
    @Cacheable(value = "users", key = "#id")
    public User getUserById(Long id) throws CustomException {
        Optional<User> userOpt = userRepository.findById(id);
        if (userOpt.isPresent()) {
            return userOpt.get();
        } else {
            throw new CustomException("User not found: " + id);
        }
    }

    @Override
    @CacheEvict(value = "users", allEntries = true)
    public User updateUser(Long id, User user) throws CustomException {
        Optional<User> userOpt = userRepository.findById(id);
        if (userOpt.isPresent()) {
            User existingUser = userOpt.get();
            if (!existingUser.isActive()) {
                throw new CustomException("Inactive user cannot be updated");
            }
            existingUser.setFullName(user.getFullName());
            existingUser.setEmail(user.getEmail());
            existingUser.setPhone(user.getPhone());
            existingUser.setUsername(user.getUsername());
            if (user.getPassword() != null && !user.getPassword().isBlank()) {
                existingUser.setPassword(passwordEncoder.encode(user.getPassword()));
            }
            return userRepository.save(existingUser);
        } else {
            throw new CustomException("User not found: " + id);
        }
    }

    @Override
    @CacheEvict(value = "users", allEntries = true)
    public User updateProfile(Long id, UpdateUserRequest request) throws CustomException {
        User existingUser = userRepository.findById(id)
                .orElseThrow(() -> new CustomException("User not found: " + id));

        if (!existingUser.isActive()) {
            throw new CustomException("Inactive user cannot be updated");
        }

        // Validate unique username if changed
        if (!existingUser.getUsername().equalsIgnoreCase(request.getUsername())) {
            Optional<User> byUsername = userRepository.findByUsername(request.getUsername());
            if (byUsername.isPresent() && byUsername.get().getId() != id) {
                throw new CustomException("Username '" + request.getUsername() + "' is already in use");
            }
            existingUser.setUsername(request.getUsername());
        }

        // Validate unique email if changed
        if (!existingUser.getEmail().equalsIgnoreCase(request.getEmail())) {
            Optional<User> byEmail = userRepository.findByEmail(request.getEmail());
            if (byEmail.isPresent() && byEmail.get().getId() != id) {
                throw new CustomException("Email '" + request.getEmail() + "' is already in use");
            }
            existingUser.setEmail(request.getEmail());
        }

        existingUser.setFullName(request.getFullName());
        existingUser.setPhone(request.getPhone());

        // Update password if newPassword provided
        if (request.getNewPassword() != null && !request.getNewPassword().isBlank()) {
            if (request.getNewPassword().length() < 6) {
                throw new CustomException("Password must be at least 6 characters long");
            }
            if (request.getCurrentPassword() != null && !request.getCurrentPassword().isBlank()) {
                if (!passwordEncoder.matches(request.getCurrentPassword(), existingUser.getPassword())) {
                    throw new CustomException("Current password does not match");
                }
            }
            existingUser.setPassword(passwordEncoder.encode(request.getNewPassword()));
        }

        return userRepository.save(existingUser);
    }

    @Override
    @Cacheable(value = "users", key = "'all'")
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    @Override
    @CacheEvict(value = "users", allEntries = true)
    public void deleteUser(Long id) throws CustomException {
        Optional<User> userOpt = userRepository.findById(id);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            user.setActive(false);
            userRepository.save(user);
        } else {
            throw new CustomException("User does not exist: " + id);
        }
    }
}
