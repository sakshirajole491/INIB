package com.onlineexam.controller.admin;

import com.onlineexam.entity.Question;
import com.onlineexam.service.ExamService;
import com.onlineexam.service.QuestionService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin/questions")
public class QuestionManagementController {

    private final QuestionService questionService;
    private final ExamService examService;

    public QuestionManagementController(QuestionService questionService, ExamService examService) {
        this.questionService = questionService;
        this.examService = examService;
    }

    @GetMapping
    public String listQuestions(Model model, @RequestParam(value = "examId", required = false) Long examId) {
        model.addAttribute("exams", examService.findAll());
        if (examId != null)
            model.addAttribute("questions", questionService.findByExam(examId));
        return "admin/questions";
    }

    @GetMapping("/create")
    public String createForm(Model model) {
        model.addAttribute("question", new Question());
        model.addAttribute("exams", examService.findAll());
        return "admin/question-form";
    }

    @PostMapping("/create")
    public String createQuestion(@RequestParam("examId") Long examId,
            @Valid @ModelAttribute("question") Question question,
            BindingResult result, Model model) {
        if (result.hasErrors()) {
            model.addAttribute("exams", examService.findAll());
            return "admin/question-form";
        }
        questionService.addQuestion(examId, question);
        return "redirect:/admin/questions?examId=" + examId;
    }

    @PostMapping("/delete/{id}")
    public String deleteQuestion(@PathVariable("id") Long id) {
        questionService.deleteQuestion(id);
        return "redirect:/admin/questions";
    }
}
