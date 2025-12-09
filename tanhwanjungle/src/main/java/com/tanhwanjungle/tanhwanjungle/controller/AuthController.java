package com.tanhwanjungle.tanhwanjungle.controller;

import com.tanhwanjungle.tanhwanjungle.controller.dto.*;
import com.tanhwanjungle.tanhwanjungle.entity.User;
import com.tanhwanjungle.tanhwanjungle.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest req) {
        try {
            User created = userService.register(req.getUsername(), req.getEmail(), req.getPassword());
            return ResponseEntity.ok(new UserResponse(created.getId(), created.getUsername(), created.getEmail()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Server error");
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest req) {
        var opt = userService.authenticate(req.getEmail(), req.getPassword());
        if (opt.isPresent()) {
            var u = opt.get();
            return ResponseEntity.ok(new UserResponse(u.getId(), u.getUsername(), u.getEmail()));
        } else {
            return ResponseEntity.status(401).body("Invalid credentials");
        }
    }
}
