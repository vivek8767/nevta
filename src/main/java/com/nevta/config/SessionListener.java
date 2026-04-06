package com.nevta.config;

import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.HttpSessionEvent;
import jakarta.servlet.http.HttpSessionListener;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * Listener to manage session registration and cleanup.
 * This helps in maintaining the 'one session per user' rule.
 */
@Component
@Slf4j
public class SessionListener implements HttpSessionListener {

    private final UserSessionRegistry sessionRegistry;

    public SessionListener(UserSessionRegistry sessionRegistry) {
        this.sessionRegistry = sessionRegistry;
    }

    @Override
    public void sessionCreated(HttpSessionEvent se) {
        log.info("New session created: {}", se.getSession().getId());
    }

    @Override
    public void sessionDestroyed(HttpSessionEvent se) {
        HttpSession session = se.getSession();
        String email = (String) session.getAttribute("loggedInEmail");
        
        if (email != null) {
            log.info("Session destroyed for user: {}. Session ID: {}", email, session.getId());
            sessionRegistry.removeSession(email, session.getId());
        } else {
            log.info("Anonymous session destroyed: {}", session.getId());
            // Optional: remove by object reference as fallback
            sessionRegistry.removeSessionByObject(session);
        }
    }
}
