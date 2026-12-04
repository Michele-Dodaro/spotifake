package org.app.spotifake_java.config;

import org.app.spotifake_java.entity.Person;
import org.app.spotifake_java.repository.PersonRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public UserDetailsService userDetailsService(PersonRepository personRepository) {
        return username -> {
            Person p = personRepository.findByUsername(username);
            if (p == null) {
                throw new UsernameNotFoundException(username);
            }
            return User.withUsername(p.getUsername())
                    .password(p.getPassword())
                    .roles(p.getRole().name())
                    .build();
        };
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .cors(Customizer.withDefaults())
                .httpBasic(Customizer.withDefaults())
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers("/api/persons/me/**").authenticated()
                        .requestMatchers("/api/songs/*/like").authenticated()
                        .requestMatchers(HttpMethod.POST, "/api/albums/new", "/api/songs/new").hasRole("ARTIST")
                        .requestMatchers(HttpMethod.POST, "/api/genres/new").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/genres/*").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/albums/*").hasAnyRole("ARTIST", "ADMIN")
                        .requestMatchers("/api/persons/*/admin").hasRole("ADMIN")
                        .anyRequest().permitAll()
                );
        return http.build();
    }
}
