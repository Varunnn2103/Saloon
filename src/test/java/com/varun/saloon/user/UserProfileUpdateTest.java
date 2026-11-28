package com.varun.saloon.user;

import com.varun.saloon.BaseIntegrationTest;
import com.varun.saloon.common.exception.CustomException;
import com.varun.saloon.user.dto.UpdateUserRequest;
import com.varun.saloon.user.model.Role;
import com.varun.saloon.user.model.User;
import com.varun.saloon.user.repository.UserRepository;
import com.varun.saloon.user.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;

public class UserProfileUpdateTest extends BaseIntegrationTest {

    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private Long testUserId;

    @BeforeEach
    void setUp() {
        userRepository.deleteAll();

        User user = new User();
        user.setUsername("initial.user");
        user.setPassword(passwordEncoder.encode("InitialPass123!"));
        user.setFullName("Initial User");
        user.setEmail("initial@example.com");
        user.setPhone("+10000000000");
        user.setRole(Role.CUSTOMER);
        user.setActive(true);
        User saved = userRepository.save(user);
        testUserId = saved.getId();

        User otherUser = new User();
        otherUser.setUsername("existing.other");
        otherUser.setPassword(passwordEncoder.encode("Pass123!"));
        otherUser.setFullName("Other User");
        otherUser.setEmail("other@example.com");
        otherUser.setPhone("+11111111111");
        otherUser.setRole(Role.OWNER);
        otherUser.setActive(true);
        userRepository.save(otherUser);
    }

    @Test
    void updatesProfileDetailsSuccessfully() throws Exception {
        UpdateUserRequest request = new UpdateUserRequest();
        request.setUsername("updated.username");
        request.setFullName("Updated Full Name");
        request.setEmail("updated@example.com");
        request.setPhone("+19999999999");

        User updated = userService.updateProfile(testUserId, request);

        assertEquals("updated.username", updated.getUsername());
        assertEquals("Updated Full Name", updated.getFullName());
        assertEquals("updated@example.com", updated.getEmail());
        assertEquals("+19999999999", updated.getPhone());
    }

    @Test
    void updatesPasswordWithBcryptEncoding() throws Exception {
        UpdateUserRequest request = new UpdateUserRequest();
        request.setUsername("initial.user");
        request.setFullName("Initial User");
        request.setEmail("initial@example.com");
        request.setPhone("+10000000000");
        request.setCurrentPassword("InitialPass123!");
        request.setNewPassword("BrandNewSecurePass456!");

        User updated = userService.updateProfile(testUserId, request);

        assertTrue(passwordEncoder.matches("BrandNewSecurePass456!", updated.getPassword()),
                "New password must be BCrypt encoded and match");
        assertFalse(passwordEncoder.matches("InitialPass123!", updated.getPassword()),
                "Old password must no longer match");
    }

    @Test
    void rejectsDuplicateUsername() {
        UpdateUserRequest request = new UpdateUserRequest();
        request.setUsername("existing.other"); // Already taken by otherUser
        request.setFullName("Initial User");
        request.setEmail("initial@example.com");
        request.setPhone("+10000000000");

        CustomException ex = assertThrows(CustomException.class, () ->
                userService.updateProfile(testUserId, request));

        assertTrue(ex.getMessage().contains("already in use"));
    }

    @Test
    void rejectsIncorrectCurrentPassword() {
        UpdateUserRequest request = new UpdateUserRequest();
        request.setUsername("initial.user");
        request.setFullName("Initial User");
        request.setEmail("initial@example.com");
        request.setPhone("+10000000000");
        request.setCurrentPassword("WrongPassword!");
        request.setNewPassword("BrandNewPass789!");

        CustomException ex = assertThrows(CustomException.class, () ->
                userService.updateProfile(testUserId, request));

        assertTrue(ex.getMessage().contains("Current password does not match"));
    }
}
