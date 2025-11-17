package com.example.assignment.service.user;

import com.example.assignment.dto.user.UserRegisterDTO;
import com.example.assignment.dto.user.UserResponseDTO;
import com.example.assignment.entity.User;

import com.example.assignment.entity.User;

import java.util.Optional;

public interface UserService {

    User registerUser(User user);

    User updateUser(User user);

    User findByEmail(String email);

    User findById(Long id);

    void deleteUser(Long id);

    User getCurrentUser();
}
