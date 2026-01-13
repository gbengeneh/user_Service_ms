package com.semester3.user_service.controller;

import com.semester3.user_service.dto.*;
import com.semester3.user_service.entity.RefreshToken;
import com.semester3.user_service.entity.User;
import com.semester3.user_service.service.*;
import com.semester3.user_service.util.JwtUtil;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
public class LoginController {

    private final AuthenticationManager authenticationManager;
    private final UserService userService;
    private final RefreshTokenService refreshTokenService;
    private final JwtUtil jwtUtil;

    public LoginController(AuthenticationManager authenticationManager,
                           UserService userService,
                           RefreshTokenService refreshTokenService,
                           JwtUtil jwtUtil) {
        this.authenticationManager = authenticationManager;
        this.userService = userService;
        this.refreshTokenService = refreshTokenService;
        this.jwtUtil = jwtUtil;
    }

    // LOGIN (identifier + password)
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        try {
            // Clear any existing authentication
            SecurityContextHolder.getContext().setAuthentication(null);

            //  Authenticate user
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
            );

            // 2️⃣ Load user
            UserDetails userDetails = (UserDetails) authentication.getPrincipal();
            String username = userDetails.getUsername();
            User user = userService.findByUsername(username)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            // 3️⃣ Generate tokens
            String accessToken = jwtUtil.generateAccessToken(user.getEmail());
            RefreshToken refreshToken = refreshTokenService.createRefreshToken(user);

            // 4️⃣ Prepare response
            AuthUserResponse response = new AuthUserResponse(
                    user.getId(),
                    user.getUsername(),
                    user.getEmail(),
                    user.getRoles(),
                    accessToken,
                    refreshToken.getToken()
            );

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(401).body("Invalid credentials");
        }
    }
}
