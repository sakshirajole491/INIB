package com.onlineexam.controller.auth;

import com.onlineexam.dto.UserRegistrationDto;
import com.onlineexam.entity.User;
import com.onlineexam.service.OtpService;
import com.onlineexam.service.UserService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class RegistrationController {

    private final UserService userService;
    private final OtpService otpService;

    public RegistrationController(UserService userService, OtpService otpService) {
        this.userService = userService;
        this.otpService = otpService;
    }

    @GetMapping("/register")
    public String showRegistrationForm(Model model) {
        model.addAttribute("user", new UserRegistrationDto());
        return "auth/register";
    }

    @PostMapping("/register")
    public String registerUser(@Valid @ModelAttribute("user") UserRegistrationDto registrationDto,
            BindingResult result,
            Model model,
            HttpSession session) {
        if (result.hasErrors()) {
            return "auth/register";
        }
        try {
            User user = userService.registerNewUser(registrationDto);
            otpService.createOtpForUser(user);
            session.setAttribute("unverifiedUsername", user.getUsername());
            model.addAttribute("message", "Registration successful. Enter the OTP sent to your email.");
            return "redirect:/verify-otp";
        } catch (IllegalStateException ex) {
            model.addAttribute("registrationError", ex.getMessage());
            return "auth/register";
        }
    }
}
