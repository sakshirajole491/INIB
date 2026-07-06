package com.onlineexam.repository;

import com.onlineexam.entity.ExamSession;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ExamSessionRepository extends JpaRepository<ExamSession, Long> {
    List<ExamSession> findByUserId(Long userId);
}
