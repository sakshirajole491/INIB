package com.onlineexam.service;

import com.onlineexam.entity.Exam;
import com.onlineexam.repository.ExamRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ExamService {
    private final ExamRepository examRepository;

    public ExamService(ExamRepository examRepository) {
        this.examRepository = examRepository;
    }

    public Exam createExam(Exam exam) {
        return examRepository.save(exam);
    }

    public Exam updateExam(Exam exam) {
        return examRepository.save(exam);
    }

    public void deleteExam(Long id) {
        examRepository.deleteById(id);
    }

    public Exam findById(Long id) {
        return examRepository.findById(id).orElse(null);
    }

    public List<Exam> findAll() {
        return examRepository.findAll();
    }

    public List<Exam> findPublished(boolean published) {
        return examRepository.findByPublished(published);
    }
}
