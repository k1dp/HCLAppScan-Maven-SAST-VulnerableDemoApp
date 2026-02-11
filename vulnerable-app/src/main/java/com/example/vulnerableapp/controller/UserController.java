package com.example.vulnerableapp.controller;

import com.example.vulnerableapp.model.User;
import com.example.vulnerableapp.service.UserService;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/users")
public class UserController {

    // VULNERABILITY: Log4j 2.14.1 - Log4Shell CVE-2021-44228
    private static final Logger logger = LogManager.getLogger(UserController.class);

    @Autowired
    private UserService userService;

    /**
     * VULNERABILITY: SQL Injection + Sensitive Information Disclosure
     * GET /api/users/search?username=admin' OR '1'='1
     * Returns ALL users including passwords, SSNs, credit cards
     */
    @GetMapping("/search")
    public ResponseEntity<?> searchUser(
            @RequestParam String username,
            HttpServletResponse response) {

        // VULNERABILITY: No input validation
        // VULNERABILITY: Log4Shell - logging user-controlled input
        logger.info("Search request for username: " + username);

        // VULNERABILITY: CORS - allow all origins (Security Misconfiguration)
        response.setHeader("Access-Control-Allow-Origin", "*");
        response.setHeader("X-Powered-By", "Java/Spring-2.6.0"); // VULNERABILITY: Version disclosure

        // VULNERABILITY: SQL Injection via service layer
        List<Map<String, Object>> users = userService.findUserByUsernameUnsafe(username);

        // VULNERABILITY: Returns sensitive data (passwords, SSN, credit cards)
        return ResponseEntity.ok(users);
    }

    /**
     * VULNERABILITY: SQL Injection in login + Sensitive Information Disclosure
     * POST /api/users/login
     * Body: {"username": "admin'--", "password": "anything"}
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> credentials) {
        String username = credentials.get("username");
        String password = credentials.get("password");

        // VULNERABILITY: Logging credentials in plain text
        logger.info("Login attempt - Username: " + username + " Password: " + password);

        // VULNERABILITY: SQL Injection
        List<Map<String, Object>> result = userService.authenticateUser(username, password);

        if (!result.isEmpty()) {
            Map<String, Object> response = new HashMap<>();
            response.put("status", "success");
            // VULNERABILITY: Returns full user data including password in response
            response.put("user", result.get(0));
            // VULNERABILITY: Hardcoded JWT secret (Security Misconfiguration)
            response.put("token", "eyJhbGciOiJIUzI1NiJ9.admin.HARDCODED_SECRET_KEY_12345");
            return ResponseEntity.ok(response);
        }

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid credentials");
    }

    /**
     * VULNERABILITY: Sensitive Information Disclosure
     * Returns all users with ALL sensitive fields (passwords, SSN, CC numbers)
     * No authentication/authorization required
     */
    @GetMapping("/all")
    public ResponseEntity<?> getAllUsers() {
        // VULNERABILITY: No auth check - anyone can get all user data
        List<User> users = userService.getAllUsers();
        return ResponseEntity.ok(users);
    }

    /**
     * VULNERABILITY: SQL Injection in user lookup by ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getUserById(@PathVariable Long id) {
        Optional<User> user = userService.getUserById(id);
        if (user.isPresent()) {
            // VULNERABILITY: Returns full user object including password, SSN, CC
            return ResponseEntity.ok(user.get());
        }
        return ResponseEntity.notFound().build();
    }

    /**
     * VULNERABILITY: No input validation, no auth, stores plain-text password
     */
    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@RequestBody User user) {
        // VULNERABILITY: No validation, no password hashing
        // VULNERABILITY: Admin role can be set by anyone
        User saved = userService.saveUser(user);

        // VULNERABILITY: Sensitive data returned in response
        Map<String, Object> response = new HashMap<>();
        response.put("id", saved.getId());
        response.put("username", saved.getUsername());
        response.put("password", saved.getPassword()); // VULNERABILITY: Password echoed back
        response.put("creditCard", saved.getCreditCard());
        return ResponseEntity.ok(response);
    }

    /**
     * VULNERABILITY: SQL Injection in DELETE operation
     */
    @DeleteMapping("/delete")
    public ResponseEntity<?> deleteUser(@RequestParam String username) {
        // VULNERABILITY: No auth check + SQL Injection
        userService.deleteUserUnsafe(username);
        return ResponseEntity.ok("User deleted: " + username);
    }
}
