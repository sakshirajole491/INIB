package com.onlineexam.service;

import com.onlineexam.entity.OtpVerification;
import com.onlineexam.entity.User;
import com.onlineexam.repository.OtpVerificationRepository;
import com.onlineexam.util.EmailUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class OtpService {

    private final OtpVerificationRepository otpRepository;
    private final EmailUtil emailUtil;

    public OtpService(OtpVerificationRepository otpRepository, EmailUtil emailUtil) {
        this.otpRepository = otpRepository;
        this.emailUtil = emailUtil;
    }

    @Transactional
    public OtpVerification createOtpForUser(User user) {
        OtpVerification otp = otpRepository.findByUser(user).orElse(new OtpVerification());
        String code = String.valueOf(100000 + (int) (Math.random() * 900000));
        otp.setUser(user);
        otp.setCode(code);
        otp.setExpiresAt(LocalDateTime.now().plusMinutes(15));
        otp.setVerified(false);
        otpRepository.save(otp);
        emailUtil.sendOtp(user.getEmail(), code);
        return otp;
    }

    public boolean verifyOtp(User user, String code) {
        return otpRepository.findByUser(user)
                .filter(otp -> otp.getCode().equals(code) && otp.getExpiresAt().isAfter(LocalDateTime.now()))
                .map(otp -> {
                    otp.setVerified(true);
                    otpRepository.save(otp);
                    return true;
                }).orElse(false);
    }
}
