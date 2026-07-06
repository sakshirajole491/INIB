package com.onlineexam.service;

import com.onlineexam.entity.Subject;
import com.onlineexam.repository.SubjectRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SubjectService {
    private final SubjectRepository subjectRepository;

    public SubjectService(SubjectRepository subjectRepository) {
        this.subjectRepository = subjectRepository;
    }

    public Subject createSubject(Subject s) {
        return subjectRepository.save(s);
    }

    public Subject updateSubject(Subject s) {
        return subjectRepository.save(s);
    }

    public void deleteSubject(Long id) {
        subjectRepository.deleteById(id);
    }

    public Subject findById(Long id) {
        return subjectRepository.findById(id).orElse(null);
    }

    public List<Subject> findAll() {
        return subjectRepository.findAll();
    }
}
