package com.aifoodtracker.backend_api.auth;

import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthController(UserRepository userRepository,
                          PasswordEncoder passwordEncoder,
                          JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    // The JSON the app sends: {"email": "...", "password": "..."}
    public record AuthRequest(String email, String password) {}

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody AuthRequest req) {
        if (req.email() == null || req.email().isBlank()
                || req.password() == null || req.password().length() < 6) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Email is required and password must be at least 6 characters"));
        }
        if (userRepository.findByEmail(req.email()).isPresent()) {
            return ResponseEntity.status(409)
                    .body(Map.of("error", "Email already registered"));
        }

        User user = new User();
        user.setEmail(req.email());
        user.setPassword(passwordEncoder.encode(req.password())); // never store the plain password
        userRepository.save(user);

        return ResponseEntity.ok(Map.of("token", jwtUtil.generateToken(user.getEmail())));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody AuthRequest req) {
        Optional<User> found = userRepository.findByEmail(req.email());

        if (found.isEmpty()
                || !passwordEncoder.matches(req.password(), found.get().getPassword())) {
            return ResponseEntity.status(401)
                    .body(Map.of("error", "Invalid email or password"));
        }

        return ResponseEntity.ok(Map.of("token", jwtUtil.generateToken(found.get().getEmail())));
    }
}