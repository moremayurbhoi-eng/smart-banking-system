package com.smartbank.web;

import com.smartbank.model.User;
import com.smartbank.repo.UserRepository;
import com.smartbank.security.JwtService;
import com.smartbank.service.AccountService;
import jakarta.validation.Valid;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/api/auth") public class AuthController {
    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final JwtService jwt;
    private final AccountService accountService;

    @PostMapping("/register")
    public Map<String, Object> register(@Valid @RequestBody Dtos.RegisterReq r) {
        String email = r.email().trim().toLowerCase();
        if (users.existsByEmail(email)) throw new ApiException(HttpStatus.CONFLICT, "An account with this email already exists");
        var u = new User();
        u.setFullName(r.fullName().trim()); u.setEmail(email); u.setPassword(encoder.encode(r.password()));
        users.save(u);
        accountService.open(u, "SAVINGS");
        return session(u);
    }

    @PostMapping("/login")
    public Map<String, Object> login(@Valid @RequestBody Dtos.LoginReq r) {
        var u = users.findByEmail(r.email().trim().toLowerCase())
            .filter(x -> encoder.matches(r.password(), x.getPassword()))
            .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Email or password is incorrect"));
        if (!u.isEnabled()) throw new ApiException(HttpStatus.FORBIDDEN, "This profile is disabled. Contact support.");
        return session(u);
    }

    private Map<String, Object> session(User u) { return Map.of("token", jwt.generate(u), "user", u); }


    public AuthController(UserRepository users, PasswordEncoder encoder, JwtService jwt, AccountService accountService) { this.users = users; this.encoder = encoder; this.jwt = jwt; this.accountService = accountService; }
}
