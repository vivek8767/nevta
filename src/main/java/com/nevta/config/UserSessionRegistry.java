package com.nevta.config;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Registry to keep track of active user sessions by email.
 * This enables the 'one user per credential' rule.
 */
@Component
public class UserSessionRegistry {

    // Map of user email to current active session
    private final Map<String, HttpSession> activeSessions = new ConcurrentHashMap<>();

    /**
     * Registers a new session for a user.
     * If a session already exists for this email, it will be invalidated.
     */
    public void registerSession(String email, HttpSession newSession) {
        HttpSession oldSession = activeSessions.get(email);
        
        if (oldSession != null && !oldSession.getId().equals(newSession.getId())) {
            try {
                // Invalidate the previous session
                oldSession.invalidate();
            } catch (IllegalStateException e) {
                // Session already invalidated, ignore
            }
        }
        
        activeSessions.put(email, newSession);
    }

    /**
     * Removes a specific session from the registry if it matches the current active one.
     */
    public void removeSession(String email, String sessionId) {
        if (email != null && sessionId != null) {
            HttpSession current = activeSessions.get(email);
            if (current != null && sessionId.equals(current.getId())) {
                activeSessions.remove(email);
            }
        }
    }

    /**
     * Fallback to remove by object reference.
     */
    public void removeSessionByObject(HttpSession session) {
        if (session == null) return;
        activeSessions.entrySet().removeIf(entry -> entry.getValue().equals(session));
    }
}
