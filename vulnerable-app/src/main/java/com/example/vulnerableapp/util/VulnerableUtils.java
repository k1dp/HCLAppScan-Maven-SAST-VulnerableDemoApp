package com.example.vulnerableapp.util;

import org.apache.commons.text.StringSubstitutor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Utility class demonstrating multiple vulnerability categories
 */
public class VulnerableUtils {

    private static final Logger logger = LogManager.getLogger(VulnerableUtils.class);

    // ============================================================
    // VULNERABILITY: Sensitive Information Disclosure
    // Hardcoded credentials and secrets in source code
    // ============================================================
    public static final String DB_PASSWORD        = "SuperSecret@DB2024!";
    public static final String API_SECRET_KEY     = "sk-prod-xK9mN2pL8qR5vT3wY7zA";
    public static final String AWS_ACCESS_KEY     = "AKIAIOSFODNN7EXAMPLE";
    public static final String AWS_SECRET_KEY     = "wJalrXUtnFEMI/K7MDENG/bPxRfiCYEXAMPLEKEY";
    public static final String JWT_SECRET         = "my_hardcoded_jwt_secret_key_12345";
    public static final String ENCRYPTION_KEY     = "1234567890abcdef";  // 16-char AES key
    public static final String SMTP_PASSWORD      = "EmailPass@2024";
    public static final String STRIPE_SECRET_KEY  = "sk_live_51FakeKeyForDemo123456789";
    public static final String ADMIN_DEFAULT_PASS = "admin123";

    // ============================================================
    // VULNERABILITY: Command Injection
    // User input is directly passed to Runtime.exec()
    // Attack: input = "localhost; cat /etc/passwd"
    // ============================================================
    public static String pingHost(String host) throws IOException {
        // VULNERABILITY: Command injection - user input not sanitized
        String command = "ping -c 1 " + host;
        logger.info("Executing system command: " + command);

        // VULNERABILITY: OS command injection
        Process process = Runtime.getRuntime().exec(new String[]{"sh", "-c", command});
        BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
        StringBuilder output = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
            output.append(line).append("\n");
        }
        return output.toString();
    }

    // ============================================================
    // VULNERABILITY: CVE-2022-42889 (Text4Shell)
    // Apache Commons Text 1.9 - StringSubstitutor with script interpolation
    // Attack: input = "${script:javascript:java.lang.Runtime.getRuntime().exec('calc')}"
    // ============================================================
    public static String processTemplate(String userInput) {
        Map<String, String> vars = new HashMap<>();
        vars.put("app", "VulnerableApp");
        vars.put("version", "1.0");

        // VULNERABILITY: Text4Shell - passes user input through StringSubstitutor
        // which supports script:// and url:// interpolation in vulnerable versions
        StringSubstitutor substitutor = new StringSubstitutor(vars);
        substitutor.setEnableSubstitutionInVariables(true); // VULNERABILITY: enables nested substitution

        logger.info("Processing template with user input: " + userInput);
        return substitutor.replace(userInput); // VULNERABILITY: Text4Shell attack vector
    }

    // ============================================================
    // VULNERABILITY: Insecure Deserialization
    // Deserializing untrusted data from user input
    // ============================================================
    public static Object deserializeObject(byte[] data) throws IOException, ClassNotFoundException {
        // VULNERABILITY: Insecure deserialization - no validation of input
        ByteArrayInputStream bis = new ByteArrayInputStream(data);
        ObjectInputStream ois = new ObjectInputStream(bis); // VULNERABILITY: No class filtering
        return ois.readObject();
    }

    // ============================================================
    // VULNERABILITY: Path Traversal
    // ============================================================
    public static String readFile(String filename) throws IOException {
        // VULNERABILITY: No path sanitization - allows ../../../etc/passwd
        File file = new File("/app/resources/" + filename);
        logger.info("Reading file: " + file.getAbsolutePath());

        StringBuilder content = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                content.append(line).append("\n");
            }
        }
        return content.toString();
    }

    // ============================================================
    // VULNERABILITY: Weak cryptography - MD5 for password hashing
    // ============================================================
    public static String weakHash(String input) {
        try {
            java.security.MessageDigest md = java.security.MessageDigest.getInstance("MD5"); // VULNERABILITY: MD5
            byte[] hash = md.digest(input.getBytes());
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                hexString.append(String.format("%02x", b));
            }
            return hexString.toString();
        } catch (Exception e) {
            return input; // VULNERABILITY: Returns plain text on error
        }
    }
}
