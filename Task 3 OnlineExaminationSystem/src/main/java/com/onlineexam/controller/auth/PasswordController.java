package com.onlineexam.controller.auth;

import com.onlineexam.dto.PasswordResetDto;
import com.onlineexam.dto.ChangePasswordDto;
import com.onlineexam.service.PasswordResetService;
import com.onlineexam.service.UserService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class PasswordController {

    private final PasswordResetService passwordResetService;
    private final UserService userService;
    private final PasswordEncoder passwordEncoder;

    public PasswordController(PasswordResetService passwordResetService,
            UserService userService,
            PasswordEncoder passwordEncoder) {
        this.passwordResetService = passwordResetService;
        this.userService = userService;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("/forgot-password")
    public String forgotPasswordForm(Model model) {
        model.addAttribute("passwordReset", new PasswordResetDto());
        return "auth/forgot-password";
    }

    @PostMapping("/forgot-password")
    public String requestPasswordReset(@Valid @ModelAttribute("passwordReset") PasswordResetDto dto,
            BindingResult result,
            Model model) {
        if (result.hasErrors()) {
            return "auth/forgot-password";
        }
        try {
            passwordResetService.createPasswordResetToken(dto.getEmail());
            model.addAttribute("message", "Password reset link has been sent to your email if the account exists.");
            return "auth/forgot-password";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("error", ex.getMessage());
            return "auth/forgot-password";
        }
    }

    @GetMapping("/reset-password")
    public String showResetPasswordForm(@RequestParam("token") String token, Model model) {
        if (passwordResetService.validatePasswordResetToken(token) == null) {
            model.addAttribute("error", "Invalid or expired reset token.");
            return "auth/reset-password";
        }
        PasswordResetDto resetDto = new PasswordResetDto();
        resetDto.setToken(token);
        model.addAttribute("passwordReset", resetDto);
        return "auth/reset-password";
    }

    @PostMapping("/reset-password")
    public String resetPassword(@Valid @ModelAttribute("passwordReset") PasswordResetDto dto,
            BindingResult result,
            Model model) {
        if (result.hasErrors()) {
            return "auth/reset-password";
        }
        try {
            passwordResetService.resetPassword(dto.getToken(), dto.getNewPassword());
            model.addAttribute("message", "Your password has been reset successfully. Please log in.");
            return "redirect:/login";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("error", ex.getMessage());
            return "auth/reset-password";
        }
    }

    @GetMapping("/change-password")
    public String changePasswordForm(Model model) {
        model.addAttribute("changePassword", new ChangePasswordDto());
        return "auth/change-password";
    }

    @PostMapping("/change-password")
    public String changePassword(@Valid @ModelAttribute("changePassword") ChangePasswordDto dto,
            BindingResult result,
            Authentication authentication,
            Model model) {
        if (result.hasErrors()) {
            return "auth/change-password";
        }
        if (authentication == null || !authentication.isAuthenticated()) {
            model.addAttribute("error", "You must be logged in to change your password.");
            return "auth/change-password";
        }
        String username = authentication.getName();
        var user = userService.findByUsername(username);
        if (user == null) {
            model.addAttribute("error", "Authenticated user could not be found.");
            return "auth/change-password";
        }
        if (!passwordEncoder.matches(dto.getCurrentPassword(), user.getPassword())) {
            model.addAttribute("error", "Current password is incorrect.");
            return "auth/change-password";
        }
        user.setPassword(passwordEncoder.encode(dto.getNewPassword()));
        userService.save(user);
        model.addAttribute("message", "Password changed successfully.");
        return "auth/change-password";
    }
}
