package com.somnath.Admin_Panel_Rita.config;


import com.somnath.Admin_Panel_Rita.model.AdminUser; // Correct import for our AdminUser model
import com.somnath.Admin_Panel_Rita.repository.AdminUserRepository; // Correct import for our AdminUserRepository
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class AdminInitializer {


    @Bean
    public CommandLineRunner createInitialAdminUser(AdminUserRepository adminUserRepository, PasswordEncoder passwordEncoder) {
        return args -> {
            // Define the Customizable admin control section username and password use hardcode
            String defaultAdminUsername = "admin";
            String defaultAdminPassword = "somnath$23"; // The password you want to set

            // Check if an admin user with the default username already exists
            if (!adminUserRepository.existsByUsername(defaultAdminUsername)) {
                System.out.println("🚀 Initializing default admin user...");
                AdminUser adminUser = new AdminUser();
                adminUser.setUsername(defaultAdminUsername);
                adminUser.setPassword(passwordEncoder.encode(defaultAdminPassword));
                adminUser.setRole("ADMIN"); // Grant the 'ADMIN' role
                // Save the fully configured admin user to the database
                adminUserRepository.save(adminUser);
                System.out.println("\n==============================================");
                System.out.println("!!! INITIAL ADMIN USER CREATED !!!");
                System.out.println("Username: " + defaultAdminUsername);
                System.out.println("Password: " + defaultAdminPassword);
                System.out.println("==============================================");
                System.out.println("Please log in with these credentials and consider changing the password immediately.");
            } else {
                System.out.println("Admin user '" + defaultAdminUsername + "' already exists. Skipping initial creation.");
            }
        };
    }
}