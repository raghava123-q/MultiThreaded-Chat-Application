package com.example.chatapp.controller;

import com.example.chatapp.model.User;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Logger;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private static final Logger LOGGER = Logger.getLogger(AuthController.class.getName());
    
    // Thread-safe in-memory database of registered users
    private static final Map<String, User> userDatabase = new ConcurrentHashMap<>();

    static {
        // Create a default test user
        userDatabase.put("admin", new User("admin", "admin123"));
    }

    public static boolean isUserAuthenticated(String username) {
        return userDatabase.containsKey(username);
    }

    @PostMapping("/signup")
    public ResponseEntity<String> signup(@RequestBody Map<String, String> request) {
        String username = request.get("username");
        String password = request.get("password");

        if (username == null || username.trim().isEmpty() || password == null || password.trim().isEmpty()) {
            return ResponseEntity.badRequest().body("Username and password are required.");
        }

        username = username.trim();
        if (username.length() < 3 || username.length() > 15 || !username.matches("^[a-zA-Z0-9_]+$")) {
            return ResponseEntity.badRequest().body("Username must be 3-15 alphanumeric characters.");
        }

        // Case-insensitive duplicate check
        for (String registeredName : userDatabase.keySet()) {
            if (registeredName.equalsIgnoreCase(username)) {
                return ResponseEntity.badRequest().body("Username is already taken.");
            }
        }

        User newUser = new User(username, password);
        userDatabase.put(username, newUser);
        LOGGER.info("User registered successfully: " + username);
        return ResponseEntity.ok("User registered successfully. You can now log in.");
    }

    @PostMapping("/login")
    public ResponseEntity<String> login(@RequestBody Map<String, String> request) {
        String username = request.get("username");
        String password = request.get("password");

        if (username == null || password == null) {
            return ResponseEntity.badRequest().body("Username and password are required.");
        }

        User user = userDatabase.get(username.trim());
        if (user != null && user.getPassword().equals(password)) {
            LOGGER.info("User logged in: " + username);
            return ResponseEntity.ok("Login successful.");
        }

        return ResponseEntity.status(401).body("Invalid username or password.");
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<String> forgotPassword(@RequestBody Map<String, String> request) {
        String username = request.get("username");
        if (username == null || username.trim().isEmpty()) {
            return ResponseEntity.badRequest().body("Username is required.");
        }

        User user = userDatabase.get(username.trim());
        if (user == null) {
            return ResponseEntity.badRequest().body("User not found.");
        }

        // Generate a 6-digit OTP
        Random random = new Random();
        String otp = String.format("%06d", random.nextInt(1000000));
        user.setOtp(otp);
        user.setOtpExpiry(LocalDateTime.now().plusMinutes(5)); // Valid for 5 minutes

        // Print OTP to stdout console (mocking email/SMS delivery)
        System.out.println("\n==================================================");
        System.out.println("   [OTP DISPATCH MOCK]");
        System.out.println("   To User: " + user.getUsername());
        System.out.println("   Your 6-Digit Password Reset OTP is: " + otp);
        System.out.println("   (Expires in 5 minutes)");
        System.out.println("==================================================\n");

        LOGGER.info("OTP generated and printed to console for user: " + user.getUsername());
        return ResponseEntity.ok("OTP sent successfully. Please check the server terminal console log to retrieve it!");
    }

    @PostMapping("/reset-password")
    public ResponseEntity<String> resetPassword(@RequestBody Map<String, String> request) {
        String username = request.get("username");
        String otp = request.get("otp");
        String newPassword = request.get("newPassword");

        if (username == null || otp == null || newPassword == null || newPassword.trim().isEmpty()) {
            return ResponseEntity.badRequest().body("Username, OTP, and new password are required.");
        }

        User user = userDatabase.get(username.trim());
        if (user == null) {
            return ResponseEntity.badRequest().body("User not found.");
        }

        if (user.getOtp() == null || !user.getOtp().equals(otp.trim())) {
            return ResponseEntity.badRequest().body("Invalid OTP.");
        }

        if (user.getOtpExpiry() == null || user.getOtpExpiry().isBefore(LocalDateTime.now())) {
            return ResponseEntity.badRequest().body("OTP has expired.");
        }

        // Reset Password
        user.setPassword(newPassword);
        user.setOtp(null);
        user.setOtpExpiry(null);

        LOGGER.info("Password reset successfully for user: " + user.getUsername());
        return ResponseEntity.ok("Password reset successful. You can now log in.");
    }
}
