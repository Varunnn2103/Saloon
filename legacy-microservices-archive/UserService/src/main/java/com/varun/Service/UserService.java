package com.varun.Service;

import com.varun.Exception.CustomExcetion;
import com.varun.Model.User;

import java.util.List;

public interface UserService {

    User createUser(User user);

    User getUserById(Long id) throws CustomExcetion;

    User updateUser(Long id, User user) throws CustomExcetion;

    List<User> getAllUsers();

    void deleteUser(Long id) throws CustomExcetion;


}
