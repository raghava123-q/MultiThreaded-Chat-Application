package com.example.chatapp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class ChatWebApplication {
    public static void main(String[] args) {
        SpringApplication.run(ChatWebApplication.class, args);
        System.out.println("\n==================================================");
        System.out.println("   CHAT WEB APPLICATION STARTED SUCCESSFULLY");
        System.out.println("   Access locally at: http://localhost:8080");
        System.out.println("==================================================\n");
    }
}
