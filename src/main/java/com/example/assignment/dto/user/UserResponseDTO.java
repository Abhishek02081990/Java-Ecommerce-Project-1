package com.example.assignment.dto.user;

import com.example.assignment.entity.User;
import lombok.Data;

@Data
public class UserResponseDTO {
    private Long id;
    private String name;
    private String email;
    private User.Role role;
}
