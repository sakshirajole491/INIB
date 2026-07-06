package com.onlineexam.controller.admin;

import com.onlineexam.service.ExamService;
import com.onlineexam.service.QuestionService;
import com.onlineexam.service.SubjectService;
import com.onlineexam.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AdminDashboardController {

    private final UserService userService;
    private final SubjectService subjectService;
    private final ExamService examService;
    private final QuestionService questionService;

    public AdminDashboardController(UserService userService, SubjectService subjectService, ExamService examService,
            QuestionService questionService) {
        this.userService = userService;
        this.subjectService = subjectService;
        this.examService = examService;
        this.questionService = questionService;
    }

    @GetMapping("/admin/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("usersCount", userService.findByUsername("admin") != null ? 1 : 0); // placeholder
        model.addAttribute("subjectsCount", subjectService.findAll().size());
        model.addAttribute("examsCount", examService.findAll().size());
        model.addAttribute("questionsCount", questionService.findByExam(0L).size()); // placeholder: for demonstration
        return "admin/dashboard";
    }
}
