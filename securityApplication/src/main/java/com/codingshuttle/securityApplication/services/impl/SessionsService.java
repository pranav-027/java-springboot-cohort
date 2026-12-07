package com.codingshuttle.securityApplication.services.impl;

import com.codingshuttle.securityApplication.entities.Sessions;
import com.codingshuttle.securityApplication.entities.User;
import com.codingshuttle.securityApplication.repository.SessionsRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.web.authentication.session.SessionAuthenticationException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

@Service
@Slf4j
public class SessionsService {

    @Value("${user.session.limit}")
    private int SESSION_LIMIT;

    private final SessionsRepository sessionsRepository;

    public SessionsService(SessionsRepository sessionsRepository, UserServiceAdaptor userService) {
        this.sessionsRepository = sessionsRepository;
    }

    public void saveSession(User user, String token) {

        List<Sessions> userSessions = sessionsRepository.findByUser(user);

        if (userSessions.size() == SESSION_LIMIT) {
            log.info("User {} has reached the session limit. Deleting the oldest session.", user.getId());
            Sessions oldestSession = userSessions.stream()
                    .min(Comparator.comparing(Sessions::getLastUsedAt))
                    .orElseThrow(() -> new RuntimeException("No sessions found for user " + user.getId()));
            sessionsRepository.delete(oldestSession);
        }

        Sessions session = Sessions.builder()
                .user(user)
                .token(token)
                .build();

        sessionsRepository.save(session);
    }

    public void validateSession(String token) {
        Sessions sessions = sessionsRepository.findByToken(token).orElseThrow(
                () -> new SessionAuthenticationException("Session not found for token: " + token)
        );

        sessions.setLastUsedAt(LocalDateTime.now());
        sessionsRepository.save(sessions);
    }


    public void deleteSession(String refreshToken) {
        Sessions sessions = sessionsRepository.findByToken(refreshToken).orElseThrow(
                () -> new SessionAuthenticationException("Session not found for token: " + refreshToken)
        );
        sessionsRepository.delete(sessions);
    }

    public void deleteAllSessionsForUser(User user) {
        List<Sessions> userSessions = sessionsRepository.findByUser(user);
        sessionsRepository.deleteAll(userSessions);
    }
}
