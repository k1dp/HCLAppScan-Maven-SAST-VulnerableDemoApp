package com.example.vulnerableapp.service;

import com.example.vulnerableapp.model.Product;
import com.example.vulnerableapp.model.ProductRepository;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class ProductService {

    private static final Logger logger = LogManager.getLogger(ProductService.class);

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    /**
     * VULNERABILITY: SQL Injection in product search
     * Attack vector: category = "'; DROP TABLE products;--"
     */
    public List<Map<String, Object>> searchProductsByCategory(String category) {
        // VULNERABILITY: Direct string concatenation - SQL Injection
        String sql = "SELECT * FROM products WHERE category = '" + category + "'";
        logger.info("Searching products with category: " + category); // VULNERABILITY: Log4Shell trigger
        return jdbcTemplate.queryForList(sql);
    }

    /**
     * VULNERABILITY: SQL Injection in product name search
     */
    public List<Map<String, Object>> searchProductsByName(String name) {
        String sql = "SELECT id, name, description, price FROM products WHERE name LIKE '%" + name + "%'";
        return jdbcTemplate.queryForList(sql);
    }

    public Product saveProduct(Product product) {
        return productRepository.save(product);
    }
}
