package com.onlineexam.security;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.Map;

@Service
public class LoginAttemptService {

    private static final int MAX_FAILED_ATTEMPTS = 5;
    private static final int LOCK_TIME_DURATION_MINUTES = 15;

    private final Map<String, Integer> loginFailures = new HashMap<>();
    private final Map<String, LocalDateTime> lockTimeMap = new HashMap<>();

    public void loginSucceeded(String username) {
        loginFailures.remove(username);
        lockTimeMap.remove(username);
    }

    public void loginFailed(String username) {
        int attempts = loginFailures.getOrDefault(username, 0);
        attempts++;
        loginFailures.put(username, attempts);
        if (attempts >= MAX_FAILED_ATTEMPTS) {
            lockTimeMap.put(username, LocalDateTime.now());
        }
    }

    public boolean isBlocked(String username) {
        LocalDateTime lockTime = lockTimeMap.get(username);
        if (lockTime == null) {
            return false;
        }
        LocalDateTime unlockTime = lockTime.plus(LOCK_TIME_DURATION_MINUTES, ChronoUnit.MINUTES);
        if (LocalDateTime.now().isAfter(unlockTime)) {
            loginFailures.remove(username);
            lockTimeMap.remove(username);
            return false;
        }
        return true;
    }
}
