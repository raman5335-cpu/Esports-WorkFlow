package com.esports.service;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class NotificationService {
    private final JavaMailSender mailSender;

    public NotificationService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendRegistrationConfirm(String email, String playerName) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(email);
            message.setSubject("🎮 Registration Confirmed!");
            message.setText("Hello " + playerName + ",\n\nWelcome to the tournament! Your registration is successful.");
            mailSender.send(message);
        } catch (Exception e) {
            System.err.println("❌ Failed to send registration email: " + e.getMessage());
        }
    }

    public void sendResultUpdate(String email, String teamName, int score) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(email);
            message.setSubject("🏆 Match Result Update");
            message.setText("The match for team " + teamName + " is complete. Final Score: " + score);
            mailSender.send(message);
        } catch (Exception e) {
            System.err.println("❌ Failed to send result email: " + e.getMessage());
        }
    }
}