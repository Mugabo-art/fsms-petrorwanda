package com.petrorwanda.fsms.service;

import com.petrorwanda.fsms.model.User;
import com.petrorwanda.fsms.repository.UserRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.logging.Level;
import java.util.logging.Logger;

@Service
public class AuthService {
    private static final Logger logger = Logger.getLogger(AuthService.class.getName());
    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    public AuthService(UserRepository userRepository) {
        this.userRepository = userRepository;
        this.passwordEncoder = new BCryptPasswordEncoder();
    }

    /**
     * Validates user credentials using secure password hashing.
     * 
     * @return User object if valid (with password hidden), null otherwise.
     */
    public User login(String username, String password) {
        User user = userRepository.findByUsername(username);

        if (user != null && passwordEncoder.matches(password, user.getPassword())) {
            logger.log(Level.INFO, "User {0} logged in successfully with role {1}.",
                    new Object[] { username, user.getRole() });

            // Hide password before returning to controller/frontend
            User safeUser = new User();
            safeUser.setId(user.getId());
            safeUser.setUsername(user.getUsername());
            safeUser.setRole(user.getRole());
            return safeUser;
        }

        logger.log(Level.WARNING, "Failed login attempt for username: {0}", username);
        return null;
    }

    /**
     * Hashes a plain text password for secure storage.
     * 
     * @param plainPassword The plain text password
     * @return The hashed password
     */
    public String hashPassword(String plainPassword) {
        return passwordEncoder.encode(plainPassword);
    }
}
