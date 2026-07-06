package com.onlineexam.util;

import org.springframework.stereotype.Component;

@Component
public class EmailUtil {

    public void sendOtp(String email, String otpCode) {
        // In production, integrate with an SMTP provider.
        System.out.println("Sending OTP to " + email + ": " + otpCode);
    }

    public void sendPasswordResetLink(String email, String token) {
        String url = "http://localhost:8080/reset-password?token=" + token;
        System.out.println("Sending password reset link to " + email + ": " + url);
    }
}
