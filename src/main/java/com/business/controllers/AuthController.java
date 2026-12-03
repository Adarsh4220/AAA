package com.business.controllers;

import com.business.entities.User;
import com.business.repositories.UserRepository;
import com.business.security.CustomUserDetailsService;
import com.business.security.JwtUtil;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private CustomUserDetailsService userDetailsService;

    @Autowired
    private JwtUtil jwtUtil;


    // REGISTER
    @PostMapping("/register")
    public ResponseEntity<?> register(
            @RequestBody RegisterRequest request) {

        if (request.uemail() == null ||
                request.uemail().isBlank() ||
                request.upassword() == null ||
                request.upassword().isBlank()) {

            return ResponseEntity.badRequest()
                    .body("Email and password are required");
        }

        if (userRepository.findByUemail(request.uemail()).isPresent()) {

            return ResponseEntity.badRequest()
                    .body("Email already registered");
        }

        User user = new User();

        user.setUname(request.uname());
        user.setUemail(request.uemail());
        user.setUnumber(request.unumber());

        // Encrypt password before saving
        user.setUpassword(
                passwordEncoder.encode(request.upassword())
        );

        User savedUser = userRepository.save(user);

        Map<String, Object> response = new HashMap<>();

        response.put("message", "Registration successful");
        response.put("userId", savedUser.getU_id());
        response.put("name", savedUser.getUname());
        response.put("email", savedUser.getUemail());

        return ResponseEntity.ok(response);
    }


    // LOGIN
    @PostMapping("/login")
    public ResponseEntity<?> login(
            @RequestBody LoginRequest request) {

        try {

            // Authenticate user credentials
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.uemail(),
                            request.upassword()
                    )
            );

            // Load authenticated user
            UserDetails userDetails =
                    userDetailsService.loadUserByUsername(
                            request.uemail()
                    );

            // Generate JWT
            String token = jwtUtil.generateToken(userDetails);

            User user = userRepository
                    .findByUemail(request.uemail())
                    .orElseThrow();

            Map<String, Object> response = new HashMap<>();

            response.put("message", "Login successful");
            response.put("token", token);
            response.put("userId", user.getU_id());
            response.put("name", user.getUname());
            response.put("email", user.getUemail());

            return ResponseEntity.ok(response);

        } catch (AuthenticationException e) {

            return ResponseEntity.status(401)
                    .body("Invalid email or password");
        }
    }


    // Registration DTO
    public record RegisterRequest(
            String uname,
            String uemail,
            String upassword,
            Long unumber
    ) {}


    // Login DTO
    public record LoginRequest(
            String uemail,
            String upassword
    ) {}
}
