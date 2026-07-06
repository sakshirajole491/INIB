package com.onlineexam.repository;

import com.onlineexam.entity.OtpVerification;
import com.onlineexam.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface OtpVerificationRepository extends JpaRepository<OtpVerification, Long> {
    Optional<OtpVerification> findByUser(User user);

    Optional<OtpVerification> findByCode(String code);
}
