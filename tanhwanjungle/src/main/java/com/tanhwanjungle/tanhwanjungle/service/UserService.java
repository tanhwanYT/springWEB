package com.tanhwanjungle.tanhwanjungle.service;

import com.tanhwanjungle.tanhwanjungle.entity.User;
import com.tanhwanjungle.tanhwanjungle.repository.UserRepository;
import org.springframework.security.crypto.bcrypt.BCrypt;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UserService {
    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User register(String username, String email, String rawPassword) {
        if(userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Email already used");
        }
        // BCrypt 해시 생성 (workload 12 기본)
        String hashed = BCrypt.hashpw(rawPassword, BCrypt.gensalt(12));
        User u = new User(username, email, hashed);
        return userRepository.save(u);
    }

    public Optional<User> authenticate(String email, String rawPassword) {
        Optional<User> opt = userRepository.findByEmail(email);
        if(opt.isEmpty()) return Optional.empty();

        User u = opt.get();
        if(BCrypt.checkpw(rawPassword, u.getPasswordHash())) {
            return Optional.of(u);
        } else {
            return Optional.empty();
        }
    }
}
