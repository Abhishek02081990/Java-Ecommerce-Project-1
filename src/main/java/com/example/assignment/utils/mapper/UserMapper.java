package com.example.assignment.utils.mapper;


import com.example.assignment.dto.user.UserRegisterDTO;
import com.example.assignment.dto.user.UserResponseDTO;
import com.example.assignment.entity.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {


    public User toEntity(UserRegisterDTO request) {
        if (request == null) return null;

        User user = new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPassword(request.getPassword()); // encoded later in service
        return user;
    }


    public UserResponseDTO toResponse(User user) {
        if (user == null) return null;

        UserResponseDTO response = new UserResponseDTO();
        response.setId(user.getId());
        response.setName(user.getName());
        response.setEmail(user.getEmail());
        return response;
    }
}
