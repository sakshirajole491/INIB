package com.onlineexam.controller.auth;

import com.onlineexam.service.OtpService;
import com.onlineexam.service.UserService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.constraints.NotBlank;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class OtpController {

    private final UserService userService;
    private final OtpService otpService;

    public OtpController(UserService userService, OtpService otpService) {
        this.userService = userService;
        this.otpService = otpService;
    }

    @GetMapping("/verify-otp")
    public String showVerifyOtpPage(Model model) {
        return "auth/verify-otp";
    }

    @PostMapping("/verify-otp")
    public String verifyOtp(@RequestParam("code") @NotBlank String code,
            HttpSession session,
            Model model) {
        String username = (String) session.getAttribute("unverifiedUsername");
        if (username == null) {
            model.addAttribute("otpError", "No user session found. Please register first.");
            return "auth/verify-otp";
        }
        try {
            var user = userService.findByUsername(username);
            if (user == null) {
                throw new IllegalArgumentException("User not found");
            }
            boolean verified = otpService.verifyOtp(user, code);
            if (!verified) {
                model.addAttribute("otpError", "Invalid or expired OTP.");
                return "auth/verify-otp";
            }
            user.setEnabled(true);
            userService.save(user);
            session.removeAttribute("unverifiedUsername");
            model.addAttribute("message", "Your account has been verified. You may now log in.");
            return "redirect:/login";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("otpError", ex.getMessage());
            return "auth/verify-otp";
        }
    }
}
