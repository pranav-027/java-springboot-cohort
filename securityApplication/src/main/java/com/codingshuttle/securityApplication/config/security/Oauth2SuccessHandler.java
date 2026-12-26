package com.codingshuttle.securityApplication.config.security;

import com.codingshuttle.securityApplication.enums.Role;
import com.codingshuttle.securityApplication.entities.User;
import com.codingshuttle.securityApplication.services.impl.JwtService;
import com.codingshuttle.securityApplication.services.impl.SessionsService;
import com.codingshuttle.securityApplication.services.impl.UserServiceAdaptor;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Set;

@Slf4j
@Component
public class Oauth2SuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    private final UserServiceAdaptor userService;
    private final JwtService jwtService;
    private final SessionsService sessionsService;

    public Oauth2SuccessHandler(UserServiceAdaptor userService, JwtService jwtService, SessionsService sessionsService) {
        this.userService = userService;
        this.jwtService = jwtService;
        this.sessionsService = sessionsService;
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws IOException {

        OAuth2AuthenticationToken token = (OAuth2AuthenticationToken) authentication;
        DefaultOAuth2User oAuth2User = (DefaultOAuth2User) token.getPrincipal();

        if (oAuth2User == null) {
            log.error("OAuth2 user is null");
            return;
        }

        String email = oAuth2User.getAttribute("email");

        if (email == null) {
            log.error("Email attribute is null for OAuth2 user");
            return;
        }

        User user = userService.getUserByEmail(email);

        if (user == null) {
           User newUser = User.builder()
                    .email(email)
                    .name(oAuth2User.getAttribute("name"))
                    .roles(Set.of(Role.USER))
                    .build();

            user = userService.saveUser(newUser);
            log.info("New user created: {}", user);
        }

        String accessToken = jwtService.generateAccessToken(user);
        String refreshToken = jwtService.generateRefreshToken(user);
        sessionsService.saveSession(user, refreshToken);

        Cookie refreshTokenCookie = new Cookie("refreshToken", refreshToken);
//        refreshTokenCookie.setHttpOnly(true); prod only
        refreshTokenCookie.setPath(request.getContextPath() + "/");
        response.addCookie(refreshTokenCookie);

        String redirectUrl = request.getContextPath() + "/home.html?token="
                + URLEncoder.encode(accessToken, StandardCharsets.UTF_8);

       response.sendRedirect(redirectUrl);
    }
}
