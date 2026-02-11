package com.example.vulnerableapp.controller;

import com.example.vulnerableapp.model.Product;
import com.example.vulnerableapp.service.ProductService;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private static final Logger logger = LogManager.getLogger(ProductController.class);

    @Autowired
    private ProductService productService;

    /**
     * VULNERABILITY: SQL Injection via category parameter
     * GET /api/products/search?category='; DROP TABLE products;--
     */
    @GetMapping("/search")
    public ResponseEntity<?> searchByCategory(
            @RequestParam String category,
            HttpServletResponse response) {

        // VULNERABILITY: Log4Shell - user-controlled input logged
        logger.info("Product search for category: " + category);

        // VULNERABILITY: Security Misconfiguration - CORS wildcard
        response.setHeader("Access-Control-Allow-Origin", "*");
        // VULNERABILITY: Information disclosure headers
        response.setHeader("X-Powered-By", "Apache Tomcat/9.0.54");
        response.setHeader("Server", "Apache-Coyote/1.1");

        List<Map<String, Object>> products = productService.searchProductsByCategory(category);
        return ResponseEntity.ok(products);
    }

    /**
     * VULNERABILITY: SQL Injection + XSS reflected in response
     * GET /api/products/find?name=<script>alert('XSS')</script>
     */
    @GetMapping("/find")
    public ResponseEntity<?> findByName(
            @RequestParam String name,
            HttpServletResponse response) {

        // VULNERABILITY: No input sanitization/output encoding
        // XSS payload stored and reflected in JSON response without escaping
        logger.info("Finding product by name: " + name);

        List<Map<String, Object>> products = productService.searchProductsByName(name);

        // VULNERABILITY: Reflecting user input back without sanitization (XSS)
        Map<String, Object> responseBody = new HashMap<>();
        responseBody.put("query", name);         // VULNERABILITY: Unsanitized reflection
        responseBody.put("results", products);
        responseBody.put("message", "Results for: " + name); // VULNERABILITY: XSS via message field

        return ResponseEntity.ok(responseBody);
    }

    @GetMapping("/all")
    public ResponseEntity<List<Product>> getAllProducts() {
        return ResponseEntity.ok(productService.getAllProducts());
    }

    /**
     * VULNERABILITY: No input validation, mass assignment
     */
    @PostMapping("/add")
    public ResponseEntity<?> addProduct(@RequestBody Product product) {
        // VULNERABILITY: No validation, no auth
        Product saved = productService.saveProduct(product);
        return ResponseEntity.ok(saved);
    }
}
