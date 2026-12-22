package com.example.demo.Controller;

import com.example.demo.Entity.User;
import com.example.demo.Service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    public record Profile(Long id, String name, String email) {}
    public record Registration(@NotBlank @Size(max = 255) String name,
                               @NotBlank @Email @Size(max = 255) String email,
                               @NotBlank @Size(max = 255) String password) {}
    public record Login(@NotBlank String email, @NotBlank String password) {}

    private final UserService users;

    public AuthController(UserService users) {
        this.users = users;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public void register(@Valid @RequestBody Registration request) {
        users.register(request.name(), request.email(), request.password());
    }

    @PostMapping("/login")
    public Profile login(@Valid @RequestBody Login login, HttpServletRequest request) {
        User user = users.login(login.email(), login.password());
        HttpSession session = request.getSession();
        request.changeSessionId();
        Profile profile = new Profile(user.getId(), user.getName(), user.getEmail());
        session.setAttribute("profile", profile);
        return profile;
    }

    @PostMapping(value = "/logout", consumes = "application/json")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(HttpSession session) {
        session.invalidate();
    }
}
