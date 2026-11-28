package com.varun.Service.Implimentation;

import com.varun.Exception.CustomExcetion;
import com.varun.Model.User;
import com.varun.Repository.UserRepository;
import com.varun.Service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserServiceIm implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public User createUser(User user) {
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setRole(com.varun.Model.Role.CUSTOMER);
        return userRepository.save(user);
    }

    @Override
    public User getUserById(Long id) throws CustomExcetion {
        Optional<User> otp = userRepository.findById(id);
        if (otp.isPresent()) {
            return otp.get();
        } else throw new CustomExcetion("User not found");
    }

    @Override
    public User updateUser(Long id, User user) throws CustomExcetion {
        Optional<User> otp = userRepository.findById(id);
        User existingUser;
        if (otp.isPresent()) {
            existingUser = otp.get();
            if (!existingUser.isActive()) {
                throw new CustomExcetion("Inactive user cannot be updated");
            }
            existingUser.setFullName(user.getFullName());
            existingUser.setEmail(user.getEmail());
            existingUser.setPhone(user.getPhone());
            existingUser.setUsername(user.getUsername());
        } else throw new CustomExcetion("User not found" + id);

        return userRepository.save(existingUser);
    }

    @Override
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    @Override
    public void deleteUser(Long id) throws CustomExcetion {
        Optional<User> otp = userRepository.findById(id);
        if (otp.isPresent()) {
            User user = otp.get();
            user.setActive(false);
            userRepository.save(user);
        } else throw new CustomExcetion("User does not exist" + id);
    }
}
