package com.example.demo.Service;

import com.example.demo.Entity.User;
import com.example.demo.Repository.UserRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.Pbkdf2PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class UserService {
    private final UserRepository users;
    private final Pbkdf2PasswordEncoder passwords = Pbkdf2PasswordEncoder.defaultsForSpringSecurity_v5_8();

    public UserService(UserRepository users) {
        this.users = users;
    }

    public void register(String name, String email, String password) {
        if (users.existsByEmail(email.strip())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "This email is already registered.");
        }
        User user = new User();
        user.setName(name.strip());
        user.setEmail(email.strip());
        user.setPasswordHash(passwords.encode(password));
        try {
            users.saveAndFlush(user);
        } catch (DataIntegrityViolationException ex) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "This email is already registered.", ex);
        }
    }

    @Transactional
    public User login(String email, String password) {
        User user = users.findByEmail(email.strip());
        if (user != null) {
            if (user.getPasswordHash() != null) {
                if (passwords.matches(password, user.getPasswordHash())) return user;
            } else if (password.equals(user.getPassword())) {
                // Upgrade accounts created by the original portal on their next successful login.
                user.setPasswordHash(passwords.encode(password));
                user.setPassword(null);
                return user;
            }
        }
        throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Email or password is incorrect.");
    }
}
