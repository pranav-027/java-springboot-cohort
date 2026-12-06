package com.codingshuttle.securityApplication.config;

import com.codingshuttle.securityApplication.config.security.Oauth2SuccessHandler;
import com.codingshuttle.securityApplication.filters.JwtAuthFilter;
import com.codingshuttle.securityApplication.filters.LoggingFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.oauth2.client.OAuth2LoginConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class WebSecurityConfig {

    private final JwtAuthFilter jwtAuthFilter;
    private final LoggingFilter loggingFilter;
    private final Oauth2SuccessHandler oauth2SuccessHandler;

    public WebSecurityConfig(JwtAuthFilter jwtAuthFilter, LoggingFilter loggingFilter, Oauth2SuccessHandler oauth2SuccessHandler) {
        this.jwtAuthFilter = jwtAuthFilter;
        this.loggingFilter = loggingFilter;
        this.oauth2SuccessHandler = oauth2SuccessHandler;
    }

//    formLogin(formLoginConfig -> formLoginConfig.loginPage("newLogin.html"))

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) {

        return http
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class)
                .addFilterBefore(loggingFilter, JwtAuthFilter.class)
                .oauth2Login(
                        oauth2Config ->
                                oauth2Config.failureUrl("/login?error=true")
                                        .successHandler(oauth2SuccessHandler)
                )
                .authorizeHttpRequests(
                        auth -> auth
                                .requestMatchers("/posts", "/error", "/auth/**", "/home.html").permitAll()
//                                .requestMatchers("/posts/**").hasAnyRole("ADMIN","USER")
                        .anyRequest().authenticated())
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session.
                        sessionCreationPolicy(SessionCreationPolicy.STATELESS))
//                .formLogin(Customizer.withDefaults())
                .build();
    }

    @Bean
    AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

}




// custom UserDetails Service Bean based:
//    @Bean
//    UserDetailsService userDetailsService() {
//        UserDetails basicUser = User.withUsername("prav")
//                .password(passwordEncoder().encode("sad"))
//                .roles("USER")
//                .build();
//
//        UserDetails adminUser = User.withUsername("admin")
//                .password(passwordEncoder().encode("admin"))
//                .roles("ADMIN")
//                .build();
//
//        return new InMemoryUserDetailsManager(basicUser, adminUser);
//    }
//
