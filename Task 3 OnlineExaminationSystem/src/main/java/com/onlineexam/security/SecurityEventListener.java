package com.onlineexam.security;

import com.onlineexam.entity.User;
import com.onlineexam.service.UserService;
import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.event.AuthenticationFailureBadCredentialsEvent;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.stereotype.Component;

@Component
public class SecurityEventListener {

    private final UserService userService;

    public SecurityEventListener(UserService userService) {
        this.userService = userService;
    }

    @EventListener
    public void onAuthenticationFailure(AuthenticationFailureBadCredentialsEvent event) {
        String username = (String) event.getAuthentication().getPrincipal();
        User user = userService.findByUsername(username);
        if (user != null) {
            userService.increaseFailedAttempts(user);
        }
    }

    @EventListener
    public void onAuthenticationSuccess(AuthenticationSuccessEvent event) {
        String username = event.getAuthentication().getName();
        User user = userService.findByUsername(username);
        if (user != null) {
            if (!user.isAccountNonLocked()) {
                userService.unlockWhenTimeExpired(user);
            }
            userService.resetFailedAttempts(user);
        }
    }
}
