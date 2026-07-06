package com.onlineexam.controller.admin;

import com.onlineexam.service.ExamService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ReportController {

    private final ExamService examService;

    public ReportController(ExamService examService) {
        this.examService = examService;
    }

    @GetMapping("/admin/reports")
    public String reports(Model model) {
        model.addAttribute("exams", examService.findAll());
        return "admin/reports";
    }
}
