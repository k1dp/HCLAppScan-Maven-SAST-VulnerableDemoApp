package com.example.vulnerableapp.controller;

import com.example.vulnerableapp.util.VulnerableUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * VULNERABILITY: Security Misconfiguration
 * Admin endpoints with NO authentication/authorization
 */
@RestController
@RequestMapping("/admin")
public class AdminController {

    private static final Logger logger = LogManager.getLogger(AdminController.class);

    /**
     * VULNERABILITY: Sensitive Information Disclosure
     * Returns hardcoded secrets, API keys, DB credentials
     * No authentication required
     */
    @GetMapping("/config")
    public ResponseEntity<?> getConfig() {
        // VULNERABILITY: Exposing all application secrets via API
        Map<String, String> config = new HashMap<>();
        config.put("db_password",     VulnerableUtils.DB_PASSWORD);
        config.put("api_key",         VulnerableUtils.API_SECRET_KEY);
        config.put("aws_access_key",  VulnerableUtils.AWS_ACCESS_KEY);
        config.put("aws_secret_key",  VulnerableUtils.AWS_SECRET_KEY);
        config.put("jwt_secret",      VulnerableUtils.JWT_SECRET);
        config.put("stripe_key",      VulnerableUtils.STRIPE_SECRET_KEY);
        config.put("smtp_password",   VulnerableUtils.SMTP_PASSWORD);
        config.put("admin_password",  VulnerableUtils.ADMIN_DEFAULT_PASS);

        logger.warn("Config endpoint accessed - exposing secrets!");
        return ResponseEntity.ok(config);
    }

    /**
     * VULNERABILITY: Command Injection
     * POST /admin/ping?host=localhost;cat /etc/passwd
     */
    @PostMapping("/ping")
    public ResponseEntity<?> pingHost(@RequestParam String host) {
        // VULNERABILITY: Command injection via host parameter
        try {
            String result = VulnerableUtils.pingHost(host);
            return ResponseEntity.ok(Map.of("result", result));
        } catch (IOException e) {
            return ResponseEntity.ok(Map.of("error", e.getMessage()));
        }
    }

    /**
     * VULNERABILITY: Text4Shell (CVE-2022-42889)
     * POST /admin/template  body: {"template": "${script:javascript:...}"}
     */
    @PostMapping("/template")
    public ResponseEntity<?> processTemplate(@RequestBody Map<String, String> body) {
        String template = body.get("template");
        // VULNERABILITY: Text4Shell via commons-text StringSubstitutor
        String result = VulnerableUtils.processTemplate(template);
        return ResponseEntity.ok(Map.of("result", result));
    }

    /**
     * VULNERABILITY: Sensitive Information Disclosure
     * Exposes full environment and system properties - no auth
     */
    @GetMapping("/env")
    public ResponseEntity<?> getEnvironment() {
        Map<String, Object> env = new HashMap<>();
        // VULNERABILITY: Exposing all environment variables
        env.put("environment", System.getenv());
        env.put("system_properties", System.getProperties());
        env.put("java_version", System.getProperty("java.version"));
        env.put("classpath", System.getProperty("java.class.path"));
        return ResponseEntity.ok(env);
    }

    /**
     * VULNERABILITY: Path Traversal
     * GET /admin/file?name=../../etc/passwd
     */
    @GetMapping("/file")
    public ResponseEntity<?> readFile(@RequestParam String name) {
        try {
            // VULNERABILITY: Path traversal - no sanitization
            String content = VulnerableUtils.readFile(name);
            return ResponseEntity.ok(Map.of("content", content));
        } catch (IOException e) {
            // VULNERABILITY: Leaking internal path info in error messages
            return ResponseEntity.ok(Map.of(
                "error", e.getMessage(),
                "path", "/app/resources/" + name  // VULNERABILITY: Path disclosure
            ));
        }
    }
}
