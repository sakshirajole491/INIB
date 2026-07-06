package com.onlineexam.controller.student;

import com.onlineexam.entity.*;
import com.onlineexam.service.ExamSessionService;
import com.onlineexam.service.ExamService;
import com.onlineexam.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/exams")
public class StudentExamController {

    private final ExamService examService;
    private final ExamSessionService sessionService;
    private final UserService userService;

    public StudentExamController(ExamService examService, ExamSessionService sessionService, UserService userService) {
        this.examService = examService;
        this.sessionService = sessionService;
        this.userService = userService;
    }

    @GetMapping
    public String listAvailable(Model model) {
        List<Exam> exams = examService.findAll().stream().filter(Exam::isPublished).collect(Collectors.toList());
        model.addAttribute("exams", exams);
        return "student/exams";
    }

    @PostMapping("/start/{examId}")
    public String startExam(@PathVariable Long examId, Principal principal) {
        User user = userService.findByUsername(principal.getName());
        if (user == null)
            return "redirect:/login";
        ExamSession session = sessionService.startSession(user.getId(), examId);
        return "redirect:/exams/take/" + session.getId();
    }

    @GetMapping("/take/{sessionId}")
    public String takeExam(@PathVariable Long sessionId, Model model) {
        ExamSession session = sessionService.findById(sessionId);
        if (session == null)
            return "redirect:/exams";
        // prepare randomized questions and options
        List<Question> questions = new ArrayList<>(session.getExam().getQuestions());
        Collections.shuffle(questions);
        List<Map<String, Object>> qviews = new ArrayList<>();
        for (Question q : questions) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", q.getId());
            map.put("text", q.getQuestionText());
            List<Option> opts = new ArrayList<>(q.getOptions());
            Collections.shuffle(opts);
            map.put("options", opts);
            map.put("type", q.getQuestionType());
            qviews.add(map);
        }
        long remainingSeconds = 0;
        if (session.getEndTime() != null) {
            remainingSeconds = Math.max(0, Duration.between(LocalDateTime.now(), session.getEndTime()).getSeconds());
        }
        model.addAttribute("session", session);
        model.addAttribute("questions", qviews);
        model.addAttribute("remainingSeconds", remainingSeconds);
        return "student/exam-take";
    }

    @PostMapping("/submit/{sessionId}")
    public String submit(@PathVariable Long sessionId, @RequestParam Map<String, String> params, Model model) {
        // params include fields like q_<questionId> -> comma-separated option ids
        Map<Long, String> answers = new HashMap<>();
        for (String key : params.keySet()) {
            if (key.startsWith("q_")) {
                try {
                    Long qid = Long.parseLong(key.substring(2));
                    answers.put(qid, params.get(key));
                } catch (NumberFormatException ignored) {
                }
            }
        }
        ExamSession session = sessionService.submitAndScore(sessionId, answers);
        return "redirect:/exams/result/" + session.getId();
    }

    @GetMapping("/result/{sessionId}")
    public String result(@PathVariable Long sessionId, Model model) {
        ExamSession session = sessionService.findById(sessionId);
        if (session == null)
            return "redirect:/exams";
        model.addAttribute("session", session);
        return "student/exam-result";
    }

    @PostMapping("/flag/{sessionId}")
    @ResponseBody
    public String flag(@PathVariable Long sessionId) {
        sessionService.flagWarning(sessionId);
        return "OK";
    }
}
