package com.sharebite.service.impl;

import com.sharebite.dto.AuthResponse;
import com.sharebite.dto.LoginRequest;
import com.sharebite.dto.RegisterRequest;
import com.sharebite.entity.Role;
import com.sharebite.entity.TrustScore;
import com.sharebite.entity.User;
import com.sharebite.exception.DuplicateResourceException;
import com.sharebite.exception.ResourceNotFoundException;
import com.sharebite.repository.RoleRepository;
import com.sharebite.repository.TrustScoreRepository;
import com.sharebite.repository.UserRepository;
import com.sharebite.security.JwtUtil;
import com.sharebite.security.UserPrincipal;
import com.sharebite.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final TrustScoreRepository trustScoreRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;

    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("An account with this email already exists");
        }

        Set<Role> roles = new HashSet<>();
        for (String roleName : request.getRoles()) {
            Role role = roleRepository.findByRoleName(roleName.toUpperCase())
                    .orElseThrow(() -> new ResourceNotFoundException("Role not found: " + roleName));
            roles.add(role);
        }

        User user = User.builder()
                .fullName(request.getFullName())
                .email(request.getEmail())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .phone(request.getPhone())
                .userType(request.getUserType())
                .latitude(request.getLatitude())
                .longitude(request.getLongitude())
                .address(request.getAddress())
                .roles(roles)
                .build();

        user = userRepository.save(user);

        // Initialize trust score row for every new user
        TrustScore trustScore = TrustScore.builder().user(user).build();
        trustScoreRepository.save(trustScore);

        String token = jwtUtil.generateToken(new UserPrincipal(user), user.getUserId());

        return AuthResponse.builder()
                .token(token)
                .userId(user.getUserId())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .roles(roles.stream().map(Role::getRoleName).collect(Collectors.toList()))
                .build();
    }

    @Override
    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        String token = jwtUtil.generateToken(new UserPrincipal(user), user.getUserId());

        return AuthResponse.builder()
                .token(token)
                .userId(user.getUserId())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .roles(user.getRoles().stream().map(Role::getRoleName).collect(Collectors.toList()))
                .build();
    }
}
