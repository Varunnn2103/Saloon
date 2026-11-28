package com.varun.saloon.user.service;

import com.varun.saloon.common.exception.CustomException;
import com.varun.saloon.user.dto.UpdateUserRequest;
import com.varun.saloon.user.model.User;

import java.util.List;

public interface UserService {

    User createUser(User user);

    User getUserById(Long id) throws CustomException;

    User updateUser(Long id, User user) throws CustomException;

    User updateProfile(Long id, UpdateUserRequest request) throws CustomException;

    List<User> getAllUsers();

    void deleteUser(Long id) throws CustomException;
}
