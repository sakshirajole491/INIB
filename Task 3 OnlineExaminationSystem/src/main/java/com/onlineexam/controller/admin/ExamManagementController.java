package com.onlineexam.controller.admin;

import com.onlineexam.entity.Exam;
import com.onlineexam.service.ExamService;
import com.onlineexam.service.SubjectService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin/exams")
public class ExamManagementController {

    private final ExamService examService;
    private final SubjectService subjectService;

    public ExamManagementController(ExamService examService, SubjectService subjectService) {
        this.examService = examService;
        this.subjectService = subjectService;
    }

    @GetMapping
    public String listExams(Model model) {
        model.addAttribute("exams", examService.findAll());
        return "admin/exams";
    }

    @GetMapping("/create")
    public String createForm(Model model) {
        model.addAttribute("exam", new Exam());
        model.addAttribute("subjects", subjectService.findAll());
        return "admin/exam-form";
    }

    @PostMapping("/create")
    public String createExam(@Valid @ModelAttribute("exam") Exam exam, BindingResult result, Model model) {
        if (result.hasErrors()) {
            model.addAttribute("subjects", subjectService.findAll());
            return "admin/exam-form";
        }
        examService.createExam(exam);
        return "redirect:/admin/exams";
    }

    @PostMapping("/publish/{id}")
    public String publishExam(@PathVariable("id") Long id) {
        Exam exam = examService.findById(id);
        if (exam != null) {
            exam.setPublished(true);
            examService.updateExam(exam);
        }
        return "redirect:/admin/exams";
    }

    @PostMapping("/delete/{id}")
    public String deleteExam(@PathVariable("id") Long id) {
        examService.deleteExam(id);
        return "redirect:/admin/exams";
    }
}
