package com.example.vulnerableapp.service;

import com.example.vulnerableapp.model.User;
import com.example.vulnerableapp.model.UserRepository;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class UserService {

    // VULNERABILITY: Using vulnerable Log4j 2.14.1 (CVE-2021-44228 - Log4Shell)
    private static final Logger logger = LogManager.getLogger(UserService.class);

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    /**
     * VULNERABILITY: SQL Injection
     * User input is directly concatenated into SQL query without sanitization.
     * Attack vector: username = "admin' OR '1'='1" bypasses authentication
     */
    public List<Map<String, Object>> findUserByUsernameUnsafe(String username) {
        // VULNERABILITY: Direct string concatenation - SQL Injection
        String sql = "SELECT id, username, password, email, credit_card, ssn, role FROM users WHERE username = '" + username + "'";
        logger.info("Executing query: " + sql);  // VULNERABILITY: Logging raw user input (Log4Shell trigger)
        return jdbcTemplate.queryForList(sql);
    }

    /**
     * VULNERABILITY: SQL Injection in authentication
     * Allows bypass with: username = "admin'--" or "' OR '1'='1'--"
     */
    public List<Map<String, Object>> authenticateUser(String username, String password) {
        // VULNERABILITY: SQL Injection - direct concatenation
        String sql = "SELECT * FROM users WHERE username = '" + username
                + "' AND password = '" + password + "'";
        logger.info("Login attempt for user: " + username); // VULNERABILITY: Log4Shell via user-controlled input
        return jdbcTemplate.queryForList(sql);
    }

    /**
     * VULNERABILITY: Sensitive Information Disclosure
     * Returns full user object including password, SSN, credit card
     */
    public List<User> getAllUsers() {
        List<User> users = userRepository.findAll();
        // VULNERABILITY: Logging sensitive data
        users.forEach(u -> logger.debug("User loaded: " + u.getUsername() + " | PWD: " + u.getPassword()));
        return users;
    }

    /**
     * VULNERABILITY: SQL Injection in search
     */
    public List<Map<String, Object>> searchUsers(String searchTerm) {
        // VULNERABILITY: SQL Injection via LIKE clause
        String sql = "SELECT * FROM users WHERE username LIKE '%" + searchTerm + "%' OR email LIKE '%" + searchTerm + "%'";
        return jdbcTemplate.queryForList(sql);
    }

    public User saveUser(User user) {
        // VULNERABILITY: Storing plain-text password (no hashing)
        logger.info("Saving user with password: " + user.getPassword()); // VULNERABILITY: Logging plain-text password
        return userRepository.save(user);
    }

    public Optional<User> getUserById(Long id) {
        return userRepository.findById(id);
    }

    /**
     * VULNERABILITY: SQL Injection in DELETE
     */
    public void deleteUserUnsafe(String username) {
        String sql = "DELETE FROM users WHERE username = '" + username + "'";
        jdbcTemplate.execute(sql);
    }
}
