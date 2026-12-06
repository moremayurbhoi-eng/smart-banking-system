package com.smartbank;

import com.smartbank.model.User;
import com.smartbank.repo.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataSeeder {
    /** Creates the first admin. Change this password straight after the first login. */
    @Bean
    CommandLineRunner seedAdmin(UserRepository users, PasswordEncoder enc) {
        return args -> {
            if (!users.existsByEmail("admin@smartbank.com")) {
                var u = new User();
                u.setFullName("Bank Admin"); u.setEmail("admin@smartbank.com");
                u.setPassword(enc.encode("Admin@123")); u.setRole("ADMIN");
                users.save(u);
            }
        };
    }
}
