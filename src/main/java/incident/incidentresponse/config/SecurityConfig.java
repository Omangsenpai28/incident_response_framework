package incident.incidentresponse.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http, JwtFilter jwtFilter) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        // PUBLIC
                        .requestMatchers("/api/login", "/", "/index.html", "/static/**", "/error").permitAll()

                        // ALL LOGGED-IN
                        .requestMatchers("/api/user/role").authenticated()

                        // REPORTER & ANALYST: Create
                        .requestMatchers(HttpMethod.POST, "/api/incidents").hasAnyRole("REPORTER", "ANALYST")

                        // ONLY ANALYST & MANAGER: Update
                        .requestMatchers(HttpMethod.PUT, "/api/incidents/**").hasAnyRole("ANALYST", "MANAGER")

                        // REPORTER: NO access to GET incidents
                        // ANALYST & MANAGER: Can view
                        .requestMatchers("/api/incidents", "/api/incidents/**")
                        .hasAnyRole("ANALYST", "MANAGER")

                        // ONLY MANAGER: Metrics
                        .requestMatchers("/api/metrics").hasRole("MANAGER")

                        .anyRequest().authenticated()
                )
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public UserDetailsService userDetailsService() {
        return new UserDetailsServiceImpl();
    }
}