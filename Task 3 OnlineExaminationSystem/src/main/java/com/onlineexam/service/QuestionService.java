package com.onlineexam.service;

import com.onlineexam.entity.Exam;
import com.onlineexam.entity.Option;
import com.onlineexam.entity.Question;
import com.onlineexam.repository.ExamRepository;
import com.onlineexam.repository.OptionRepository;
import com.onlineexam.repository.QuestionRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

@Service
public class QuestionService {
    private final QuestionRepository questionRepository;
    private final OptionRepository optionRepository;
    private final ExamRepository examRepository;

    public QuestionService(QuestionRepository questionRepository, OptionRepository optionRepository,
            ExamRepository examRepository) {
        this.questionRepository = questionRepository;
        this.optionRepository = optionRepository;
        this.examRepository = examRepository;
    }

    public Question addQuestion(Long examId, Question q) {
        Exam exam = examRepository.findById(examId).orElseThrow();
        q.setExam(exam);
        Question saved = questionRepository.save(q);
        if (q.getOptions() != null) {
            for (Option o : q.getOptions()) {
                o.setQuestion(saved);
                optionRepository.save(o);
            }
        }
        return saved;
    }

    public Question updateQuestion(Question q) {
        // For simplicity, updating question text and marks. Option sync omitted for
        // brevity.
        return questionRepository.save(q);
    }

    public void deleteQuestion(Long id) {
        questionRepository.deleteById(id);
    }

    public List<Question> findByExam(Long examId) {
        return questionRepository.findByExamId(examId);
    }

    public void bulkImportQuestions(Long examId, List<Question> questions) {
        for (Question q : questions)
            addQuestion(examId, q);
    }
}
