package com.codingshuttle.securityApplication.config;

import com.codingshuttle.securityApplication.config.security.Oauth2SuccessHandler;
import com.codingshuttle.securityApplication.enums.Permission;
import com.codingshuttle.securityApplication.filters.JwtAuthFilter;
import com.codingshuttle.securityApplication.filters.LoggingFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;

import static com.codingshuttle.securityApplication.enums.Role.ADMIN;
import static com.codingshuttle.securityApplication.enums.Role.CREATOR;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity(securedEnabled = true)
public class WebSecurityConfig {

    private final JwtAuthFilter jwtAuthFilter;
    private final LoggingFilter loggingFilter;
    private final Oauth2SuccessHandler oauth2SuccessHandler;

    private static final String[] PUBLIC_URLS = {
            "/error", "/auth/**", "/home.html"
    };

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
                .oauth2Login(oauth2Config -> oauth2Config.failureUrl("/login?error=true").successHandler(oauth2SuccessHandler))
                .authorizeHttpRequests(
                        auth -> auth
                                .requestMatchers(PUBLIC_URLS).permitAll()
                                .requestMatchers("/admin/**").hasAnyAuthority(ADMIN.name())
                                .requestMatchers(HttpMethod.GET, "/posts/**").permitAll()
                                .requestMatchers(HttpMethod.POST, "/posts/**").hasAnyAuthority(ADMIN.name(), Permission.POST_CREATE.name())
                                .requestMatchers(HttpMethod.PUT, "/posts/**").hasAnyAuthority(ADMIN.name(), Permission.POST_UPDATE.name())
                                .requestMatchers(HttpMethod.DELETE, "/posts/**").hasAnyAuthority(ADMIN.name(), Permission.POST_DELETE.name())
                                .anyRequest().authenticated())
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session.
                        sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(ex -> ex.defaultAuthenticationEntryPointFor(
                        new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED),
                        PathPatternRequestMatcher.withDefaults().matcher("/posts/**")
                ).defaultAuthenticationEntryPointFor(
                        new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED),
                        PathPatternRequestMatcher.withDefaults().matcher("/admin/**")
                ))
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
