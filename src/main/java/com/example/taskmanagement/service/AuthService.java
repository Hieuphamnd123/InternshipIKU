package com.example.taskmanagement.service;

import com.example.taskmanagement.dto.LoginRequest;
import com.example.taskmanagement.dto.RegisterRequest;
import com.example.taskmanagement.dto.AuthResponse;
import com.example.taskmanagement.dto.UserResponse;
import com.example.taskmanagement.entity.Role;
import com.example.taskmanagement.entity.RoleName;
import com.example.taskmanagement.entity.User;
import com.example.taskmanagement.exception.DuplicateResourceException;
import com.example.taskmanagement.exception.ResourceNotFoundException;
import com.example.taskmanagement.jwt.JwtService;
import com.example.taskmanagement.repositories.RoleRepository;
import com.example.taskmanagement.repositories.UserRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.Set;

@Service
public class AuthService {
    private static final Logger logger = LoggerFactory.getLogger(AuthService.class);

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepository, RoleRepository roleRepository, PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager, JwtService jwtService) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    // Xử lý Đăng ký (/register)
    public User registerUser(RegisterRequest request) {
        logger.info("Registering user: {}", request.getUsername());
        
        if (userRepository.findByUsername(request.getUsername()).isPresent()) {
            logger.warn("Username already exists: {}", request.getUsername());
            throw new DuplicateResourceException("Username already exists!");
        }

        // Kiểm tra email có tồn tại không
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            logger.warn("Email already exists: {}", request.getEmail());
            throw new DuplicateResourceException("Email already exists!");
        }

        // Tạo User mới và mã hóa mật khẩu
        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        // Gán default role ROLE_USER
        Role userRole = roleRepository.findByName(RoleName.ROLE_USER)
                .orElseThrow(() -> {
                    logger.error("Role ROLE_USER not found");
                    return new RuntimeException("Role ROLE_USER not found");
                });
        Set<Role> roles = new HashSet<>();
        roles.add(userRole);
        user.setRoles(roles);

        User savedUser = userRepository.save(user);
        logger.info("User registered successfully: {}", request.getUsername());
        return savedUser;
    }

    // Xử lý Đăng nhập (/login)
    public AuthResponse login(LoginRequest request) {
        logger.info("Login attempt for username: {}", request.getUsername());
        
        // 1. Kiểm tra username có tồn tại không
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> {
                    logger.warn("Username not found: {}", request.getUsername());
                    return new ResourceNotFoundException("Username không tồn tại");
                });

        // 2. Xác thực bằng Spring Security
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getUsername(),
                            request.getPassword()));
        } catch (Exception e) {
            logger.warn("Invalid password for username: {}", request.getUsername());
            throw new RuntimeException("Mật khẩu không chính xác");
        }

        // 3. Sinh JWT token từ user
        UserDetails userDetails = new org.springframework.security.core.userdetails.User(
                user.getUsername(),
                user.getPassword(),
                user.getRoles().stream()
                    .map(role -> new org.springframework.security.core.authority.SimpleGrantedAuthority(role.getName().toString()))
                    .collect(java.util.stream.Collectors.toList())
        );

        String token = jwtService.generateToken(userDetails);

        // 4. Convert User entity to UserResponse
        UserResponse userResponse = new UserResponse(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getRoles().stream()
                    .map(role -> role.getName().toString())
                    .collect(java.util.stream.Collectors.toSet())
        );

        logger.info("User logged in successfully: {}", request.getUsername());
        return new AuthResponse(token, userResponse);
    }
}