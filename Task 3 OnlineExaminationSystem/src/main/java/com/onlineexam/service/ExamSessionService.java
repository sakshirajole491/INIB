package com.onlineexam.service;

import com.onlineexam.entity.*;
import com.onlineexam.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ExamSessionService {

    private final ExamRepository examRepository;
    private final UserRepository userRepository;
    private final ExamSessionRepository sessionRepository;
    private final StudentAnswerRepository answerRepository;
    private final QuestionRepository questionRepository;
    private final OptionRepository optionRepository;

    public ExamSessionService(ExamRepository examRepository, UserRepository userRepository,
            ExamSessionRepository sessionRepository, StudentAnswerRepository answerRepository,
            QuestionRepository questionRepository, OptionRepository optionRepository) {
        this.examRepository = examRepository;
        this.userRepository = userRepository;
        this.sessionRepository = sessionRepository;
        this.answerRepository = answerRepository;
        this.questionRepository = questionRepository;
        this.optionRepository = optionRepository;
    }

    @Transactional
    public ExamSession startSession(Long userId, Long examId) {
        Optional<User> u = userRepository.findById(userId);
        Optional<Exam> e = examRepository.findById(examId);
        if (u.isEmpty() || e.isEmpty())
            return null;
        Exam exam = e.get();
        User user = u.get();
        ExamSession session = new ExamSession();
        session.setExam(exam);
        session.setUser(user);
        session.setStartTime(LocalDateTime.now());
        session.setDurationMinutes(exam.getDurationMinutes());
        session.setEndTime(session.getStartTime().plusMinutes(exam.getDurationMinutes()));
        session.setTotalMarks(exam.getTotalMarks());
        sessionRepository.save(session);
        return session;
    }

    public ExamSession findById(Long id) {
        return sessionRepository.findById(id).orElse(null);
    }

    @Transactional
    public ExamSession submitAndScore(Long sessionId, Map<Long, String> answersMap) {
        ExamSession session = findById(sessionId);
        if (session == null || session.isCompleted())
            return session;
        int totalScore = 0;
        int totalMarks = 0;
        for (Question q : session.getExam().getQuestions()) {
            totalMarks += q.getMarks();
            String sel = answersMap.getOrDefault(q.getId(), "");
            StudentAnswer sa = new StudentAnswer();
            sa.setSession(session);
            sa.setQuestion(q);
            sa.setSelected(sel);
            boolean correct = false;
            int awarded = 0;
            // evaluate for single choice and multi-choice
            List<Long> selectedIds = Arrays.stream(sel.split(","))
                    .filter(s -> !s.isBlank())
                    .map(s -> {
                        try {
                            return Long.parseLong(s);
                        } catch (Exception ex) {
                            return -1L;
                        }
                    })
                    .filter(id -> id != -1L)
                    .collect(Collectors.toList());
            Set<Long> correctIds = q.getOptions().stream().filter(Option::isCorrect).map(Option::getId)
                    .collect(Collectors.toSet());
            if (!correctIds.isEmpty()) {
                if (q.getQuestionType().equals("MCQ_SINGLE") || q.getQuestionType().equals("TRUE_FALSE")) {
                    if (selectedIds.size() == 1 && correctIds.contains(selectedIds.get(0))) {
                        correct = true;
                        awarded = q.getMarks();
                    }
                } else { // MCQ_MULTI
                    if (!selectedIds.isEmpty() && new HashSet<>(selectedIds).equals(correctIds)) {
                        correct = true;
                        awarded = q.getMarks();
                    }
                }
            }
            sa.setCorrect(correct);
            sa.setMarksAwarded(awarded);
            answerRepository.save(sa);
            totalScore += awarded;
        }
        session.setScore(totalScore);
        session.setTotalMarks(totalMarks);
        session.setCompleted(true);
        session.setEndTime(LocalDateTime.now());
        sessionRepository.save(session);
        return session;
    }

    @Transactional
    public void flagWarning(Long sessionId) {
        ExamSession s = findById(sessionId);
        if (s == null)
            return;
        s.setWarnings(s.getWarnings() + 1);
        sessionRepository.save(s);
    }
}
