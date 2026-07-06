package com.onlineexam.controller.student;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class StudentDashboardController {

    @GetMapping("/student/dashboard")
    public String studentDashboard(Model model) {
        model.addAttribute("title", "Student Dashboard");
        return "student/dashboard";
    }
}
