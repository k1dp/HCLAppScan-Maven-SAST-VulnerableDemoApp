package com.example.vulnerableapp.config;

import com.example.vulnerableapp.model.Product;
import com.example.vulnerableapp.model.ProductRepository;
import com.example.vulnerableapp.model.User;
import com.example.vulnerableapp.model.UserRepository;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataInitializer {

    private static final Logger logger = LogManager.getLogger(DataInitializer.class);

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProductRepository productRepository;

    @Bean
    public CommandLineRunner initData() {
        return args -> {
            // VULNERABILITY: Seeding users with plain-text passwords and real-looking sensitive data
            User admin = new User("admin", "admin123", "admin@company.com", "ADMIN");
            admin.setCreditCard("4111111111111111"); // VULNERABILITY: CC stored in plain text
            admin.setSsn("123-45-6789");             // VULNERABILITY: SSN stored in plain text
            userRepository.save(admin);

            User john = new User("john.doe", "password123", "john.doe@company.com", "USER");
            john.setCreditCard("5500005555555559");
            john.setSsn("987-65-4321");
            userRepository.save(john);

            User jane = new User("jane.smith", "jane2024!", "jane.smith@company.com", "USER");
            jane.setCreditCard("340000000000009");
            jane.setSsn("111-22-3333");
            userRepository.save(jane);

            // Seed products
            productRepository.save(new Product("Laptop Pro", "High-performance laptop", 1299.99, "electronics"));
            productRepository.save(new Product("Wireless Mouse", "Ergonomic wireless mouse", 29.99, "accessories"));
            productRepository.save(new Product("USB Hub", "7-port USB 3.0 hub", 49.99, "accessories"));
            productRepository.save(new Product("4K Monitor", "27-inch 4K display", 599.99, "electronics"));
            productRepository.save(new Product("Mechanical Keyboard", "RGB mechanical keyboard", 149.99, "accessories"));

            // VULNERABILITY: Logging sensitive data at startup
            logger.info("Database seeded. Admin password: admin123");
            logger.info("Test user credentials - john.doe / password123");
        };
    }
}
