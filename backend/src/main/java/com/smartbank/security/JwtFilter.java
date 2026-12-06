package com.smartbank.security;

import com.smartbank.repo.UserRepository;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.List;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component public class JwtFilter extends OncePerRequestFilter {
    private final JwtService jwt;
    private final UserRepository users;

    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
            throws ServletException, IOException {
        String h = req.getHeader("Authorization");
        if (h != null && h.startsWith("Bearer ")) {
            try {
                var claims = jwt.parse(h.substring(7));
                // Re-check the user on every call so disabled profiles lose access immediately.
                users.findByEmail(claims.getSubject()).filter(u -> u.isEnabled()).ifPresent(u -> {
                    var auth = new UsernamePasswordAuthenticationToken(
                        u.getEmail(), null, List.of(new SimpleGrantedAuthority("ROLE_" + u.getRole())));
                    SecurityContextHolder.getContext().setAuthentication(auth);
                });
            } catch (Exception ignored) { /* invalid or expired token: request stays anonymous */ }
        }
        chain.doFilter(req, res);
    }


    public JwtFilter(JwtService jwt, UserRepository users) { this.jwt = jwt; this.users = users; }
}
