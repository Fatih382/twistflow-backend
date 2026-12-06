package com.twistflow.backend.controller;

import com.twistflow.backend.model.User;
import com.twistflow.backend.repository.UserRepository;
import java.util.Map;
import java.util.Optional;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    private final UserRepository userRepo;

    public AuthController(UserRepository userRepo) {
        this.userRepo = userRepo;
    }

    public record LoginRequest(String username, String password) {
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest req) {
        if (req == null || req.username() == null || req.password() == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "Username dan password wajib diisi."));
        }

        Optional<User> opt = userRepo.findByUsername(req.username().trim());
        if (opt.isEmpty() || !opt.get().getPassword().equals(req.password())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Username atau password salah."));
        }

        User u = opt.get();
        return ResponseEntity.ok(Map.of(
                "username", u.getUsername(),
                "displayName", u.getDisplayName(),
                "role", u.getRole(),
                "location", u.getLocation()
        ));
    }
}