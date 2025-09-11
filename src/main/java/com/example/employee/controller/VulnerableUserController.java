package com.example.employee.controller;

import java.sql.*;
import java.io.*;
import java.util.*;
import java.security.MessageDigest;
import javax.servlet.http.*;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestController
@RequestMapping("/api/users")
public class VulnerableUserController {
    
    private static final Logger logger = LoggerFactory.getLogger(VulnerableUserController.class);
    private Connection dbConnection;
    
    public VulnerableUserController() {
        try {
            // Vulnerability 1: Hardcoded database credentials
            this.dbConnection = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/userdb", 
                "admin", 
                "password123"
            );
        } catch (SQLException e) {
            logger.error("Database connection failed: " + e.getMessage());
        }
    }
    
    // Vulnerability 2: SQL Injection
    @GetMapping("/login")
    public ResponseEntity<String> login(@RequestParam String username, 
                                       @RequestParam String password) {
        try {
            String query = "SELECT * FROM users WHERE username = '" + username + 
                          "' AND password = '" + password + "'";
            Statement stmt = dbConnection.createStatement();
            ResultSet rs = stmt.executeQuery(query);
            
            if (rs.next()) {
                // Vulnerability 3: Sensitive data logging
                logger.info("User logged in successfully: " + username + " with password: " + password);
                return ResponseEntity.ok("Login successful");
            }
        } catch (SQLException e) {
            logger.error("Login error: " + e.getMessage());
        }
        return ResponseEntity.status(401).body("Login failed");
    }
    
    // Vulnerability 4: Path Traversal
    @GetMapping("/profile/{userId}/avatar")
    public ResponseEntity<byte[]> getUserAvatar(@PathVariable String userId,
                                               @RequestParam String filename) {
        try {
            // Direct file access without validation
            String filePath = "/uploads/avatars/" + userId + "/" + filename;
            File file = new File(filePath);
            
            if (file.exists()) {
                FileInputStream fis = new FileInputStream(file);
                byte[] data = fis.readAllBytes();
                fis.close();
                return ResponseEntity.ok(data);
            }
        } catch (IOException e) {
            logger.error("File access error: " + e.getMessage());
        }
        return ResponseEntity.notFound().build();
    }
    
    // Vulnerability 5: Weak password hashing
    @PostMapping("/register")
    public ResponseEntity<String> registerUser(@RequestBody User user) {
        try {
            // Using MD5 for password hashing (weak)
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] hashedPassword = md.digest(user.getPassword().getBytes());
            String hashedHex = Base64.getEncoder().encodeToString(hashedPassword);
            
            // Vulnerability 6: SQL Injection in INSERT
            String insertQuery = "INSERT INTO users (username, password, email) VALUES ('" + 
                               user.getUsername() + "', '" + hashedHex + "', '" + user.getEmail() + "')";
            
            Statement stmt = dbConnection.createStatement();
            stmt.executeUpdate(insertQuery);
            
            return ResponseEntity.ok("User registered successfully");
        } catch (Exception e) {
            logger.error("Registration error: " + e.getMessage());
            return ResponseEntity.status(500).body("Registration failed");
        }
    }
    
    // Vulnerability 7: Command Injection
    @PostMapping("/backup")
    public ResponseEntity<String> backupUserData(@RequestParam String userId,
                                                 @RequestParam String backupPath) {
        try {
            // Direct command execution without sanitization
            String command = "mysqldump -u admin -ppassword123 userdb users --where=\"user_id=" + 
                           userId + "\" > " + backupPath + "/backup_" + userId + ".sql";
            
            Process process = Runtime.getRuntime().exec(command);
            int exitCode = process.waitFor();
            
            if (exitCode == 0) {
                return ResponseEntity.ok("Backup created successfully");
            }
        } catch (Exception e) {
            logger.error("Backup error: " + e.getMessage());
        }
        return ResponseEntity.status(500).body("Backup failed");
    }
    
    // Vulnerability 8: Insecure deserialization
    @PostMapping("/import-profile")
    public ResponseEntity<String> importUserProfile(@RequestParam("file") MultipartFile file) {
        try {
            ObjectInputStream ois = new ObjectInputStream(file.getInputStream());
            UserProfile profile = (UserProfile) ois.readObject(); // Unsafe deserialization
            ois.close();
            
            // Save profile to database
            saveUserProfile(profile);
            
            return ResponseEntity.ok("Profile imported successfully");
        } catch (Exception e) {
            logger.error("Profile import error: " + e.getMessage());
            return ResponseEntity.status(500).body("Import failed");
        }
    }
    
    // Vulnerability 9: XML External Entity (XXE)
    @PostMapping("/process-xml")
    public ResponseEntity<String> processXmlData(@RequestBody String xmlData) {
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            // XXE vulnerability - external entities not disabled
            DocumentBuilder builder = factory.newDocumentBuilder();
            
            StringReader reader = new StringReader(xmlData);
            InputSource source = new InputSource(reader);
            Document doc = builder.parse(source);
            
            // Process document
            return ResponseEntity.ok("XML processed successfully");
        } catch (Exception e) {
            logger.error("XML processing error: " + e.getMessage());
            return ResponseEntity.status(500).body("XML processing failed");
        }
    }
    
    // Vulnerability 10: Insecure random number generation
    @GetMapping("/reset-token")
    public ResponseEntity<String> generateResetToken(@RequestParam String email) {
        // Using predictable random number generator
        Random random = new Random(System.currentTimeMillis());
        String token = String.valueOf(Math.abs(random.nextInt()));
        
        // Store token in database
        storeResetToken(email, token);
        
        // Vulnerability 11: Information disclosure
        logger.info("Password reset token generated for " + email + ": " + token);
        
        return ResponseEntity.ok("Reset token sent to email");
    }
    
    // Vulnerability 12: Missing authorization check
    @DeleteMapping("/delete/{userId}")
    public ResponseEntity<String> deleteUser(@PathVariable String userId) {
        try {
            // No authorization check - any user can delete any account
            String deleteQuery = "DELETE FROM users WHERE user_id = " + userId;
            Statement stmt = dbConnection.createStatement();
            stmt.executeUpdate(deleteQuery);
            
            return ResponseEntity.ok("User deleted successfully");
        } catch (SQLException e) {
            logger.error("Delete error: " + e.getMessage());
            return ResponseEntity.status(500).body("Delete failed");
        }
    }
    
    // Vulnerability 13: Insecure cookie handling
    @PostMapping("/set-preferences")
    public ResponseEntity<String> setUserPreferences(@RequestParam String preferences,
                                                     HttpServletResponse response) {
        // Creating insecure cookie
        Cookie prefCookie = new Cookie("user_prefs", preferences);
        prefCookie.setMaxAge(86400); // 24 hours
        // Missing: HttpOnly, Secure, SameSite attributes
        response.addCookie(prefCookie);
        
        return ResponseEntity.ok("Preferences saved");
    }
    
    // Helper methods (simplified)
    private void saveUserProfile(UserProfile profile) {
        // Implementation omitted for brevity
    }
    
    private void storeResetToken(String email, String token) {
        // Implementation omitted for brevity
    }
}
