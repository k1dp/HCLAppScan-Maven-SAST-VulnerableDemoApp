package com.example.vulnerableapp.controller;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import javax.servlet.http.HttpServletResponse;

@Controller
public class WebController {

    private static final Logger logger = LogManager.getLogger(WebController.class);

    /**
     * VULNERABILITY: Reflected XSS
     * GET /search?q=<script>alert(document.cookie)</script>
     * The 'q' parameter is rendered unescaped in the HTML template
     */
    @GetMapping("/search")
    public String searchPage(
            @RequestParam(required = false, defaultValue = "") String q,
            Model model,
            HttpServletResponse response) {

        // VULNERABILITY: Log4Shell - user-controlled input logged
        logger.info("Web search request: " + q);

        // VULNERABILITY: No input sanitization - raw user input passed to template
        model.addAttribute("searchQuery", q);
        model.addAttribute("pageTitle", "Search: " + q); // VULNERABILITY: XSS in title

        // VULNERABILITY: Missing security headers
        // No: X-XSS-Protection, X-Frame-Options, Content-Security-Policy
        // No: X-Content-Type-Options

        return "search";
    }

    /**
     * VULNERABILITY: Stored XSS via comment parameter
     * GET /comment?text=<img src=x onerror=alert('XSS')>
     */
    @GetMapping("/comment")
    public String commentPage(
            @RequestParam(required = false, defaultValue = "") String text,
            @RequestParam(required = false, defaultValue = "anonymous") String author,
            Model model) {

        // VULNERABILITY: Unvalidated input passed directly to view
        model.addAttribute("commentText", text);
        model.addAttribute("author", author);

        return "comment";
    }

    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("appVersion", "1.0-SNAPSHOT");
        // VULNERABILITY: Exposing internal info
        model.addAttribute("dbUrl", "jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1");
        return "index";
    }

    /**
     * VULNERABILITY: Path traversal / information disclosure
     * GET /debug?file=../../etc/passwd
     */
    @GetMapping("/debug")
    public String debugPage(
            @RequestParam(required = false, defaultValue = "") String info,
            Model model) {

        // VULNERABILITY: Security misconfiguration - debug endpoint exposed in production
        model.addAttribute("debugInfo", info);
        model.addAttribute("javaVersion", System.getProperty("java.version"));
        model.addAttribute("osName", System.getProperty("os.name"));
        model.addAttribute("userDir", System.getProperty("user.dir"));
        // VULNERABILITY: Exposing environment variables
        model.addAttribute("envVars", System.getenv().toString());

        return "debug";
    }
}
