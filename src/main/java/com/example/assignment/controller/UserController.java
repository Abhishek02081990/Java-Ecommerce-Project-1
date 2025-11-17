package com.example.assignment.controller;

import com.example.assignment.dto.user.UserLoginDTO;
import com.example.assignment.dto.user.UserRegisterDTO;
import com.example.assignment.dto.user.UserResponseDTO;
import com.example.assignment.entity.User;
import com.example.assignment.service.user.UserService;
import com.example.assignment.utils.ApiResponse;
import com.example.assignment.utils.JwtResponse;
import com.example.assignment.utils.JwtUtil;
import com.example.assignment.utils.mapper.UserMapper;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api/users")
public class UserController {

    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final UserService userService;
    private final UserMapper userMapper;

    public UserController(AuthenticationManager authenticationManager, JwtUtil jwtUtil, UserService userService, UserMapper userMapper) {
        this.authenticationManager = authenticationManager;
        this.jwtUtil = jwtUtil;
        this.userService = userService;
        this.userMapper = userMapper;
    }


    @PostMapping("/register")
    public ResponseEntity<ApiResponse<UserResponseDTO>> registerUser(@Valid @RequestBody UserRegisterDTO userRegisterDTO) {
        try {

            User user = userService.registerUser(userMapper.toEntity(userRegisterDTO));

            return ResponseEntity.ok(new ApiResponse<>(true, "User registered successfully", userMapper.toResponse(user)));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse<>(false, e.getMessage(), null));
        }
    }


    @PostMapping("/login")
    public ResponseEntity<ApiResponse<JwtResponse>> loginUser(@Valid @RequestBody UserLoginDTO loginDTO) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(loginDTO.getEmail(), loginDTO.getPassword())
            );

            UserDetails userDetails = (UserDetails) authentication.getPrincipal();

            String role = userDetails.getAuthorities().stream()
                    .map(GrantedAuthority::getAuthority)
                    .findFirst()
                    .orElse(User.Role.CUSTOMER.name());

            String token = jwtUtil.generateToken(userDetails.getUsername(), role);

            return ResponseEntity.ok(new ApiResponse<>(true, "Login successful", new JwtResponse(token)));

        } catch (Exception e) {
            return ResponseEntity.status(401)
                    .body(new ApiResponse<>(false, "Invalid credentials", null));
        }
    }


    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<UserResponseDTO>> getUserById(@PathVariable Long id) {
        User user = userService.findById(id);

        return ResponseEntity.ok(new ApiResponse<>(true, "User found", userMapper.toResponse(user)));
    }


    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<UserResponseDTO>> updateUser(
            @PathVariable Long id,
            @Valid @RequestBody UserRegisterDTO userDTO) {

        User user = userService.findById(id);

        User updatedUser = userService.updateUser(user);


        return ResponseEntity.ok(new ApiResponse<>(true, "User updated successfully", userMapper.toResponse(user)));
    }


    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<String>> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.ok(new ApiResponse<>(true, "User deleted successfully", null));
    }
}
