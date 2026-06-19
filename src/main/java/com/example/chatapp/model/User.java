package com.example.chatapp.model;

import java.time.LocalDateTime;

public class User {
    private final String username;
    private String password;
    private String otp;
    private LocalDateTime otpExpiry;

    public User(String username, String password) {
        this.username = username.trim();
        this.password = password;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getOtp() {
        return otp;
    }

    public void setOtp(String otp) {
        this.otp = otp;
    }

    public LocalDateTime getOtpExpiry() {
        return otpExpiry;
    }

    public void setOtpExpiry(LocalDateTime otpExpiry) {
        this.otpExpiry = otpExpiry;
    }
}
