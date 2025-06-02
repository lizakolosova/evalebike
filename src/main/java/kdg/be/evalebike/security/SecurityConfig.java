package kdg.be.evalebike.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;

import static org.springframework.security.web.util.matcher.AntPathRequestMatcher.antMatcher;

@Configuration
@EnableWebSecurity
public class SecurityConfig {
    @Bean
    SecurityFilterChain securityFilterChain(final HttpSecurity security) throws Exception {
        return security
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                antMatcher("/users/set-password"),
                                antMatcher("/api/users/*/password")).permitAll()
                        .requestMatchers("/login", "/register").permitAll()
                        .requestMatchers("/admins/**").hasAnyRole("ADMIN", "SUPERADMIN")
                        .requestMatchers("/api/admins/errors/**").hasRole("ADMIN")
                        .requestMatchers("/admins").hasAnyRole("ADMIN", "SUPERADMIN")
                        .requestMatchers("/technicians/**").hasAnyRole("TECHNICIAN", "ADMIN", "SUPERADMIN")
                        .requestMatchers("/superadmins/**").hasRole("SUPERADMIN")
                        .requestMatchers("/customers/**").hasAnyRole("CUSTOMER", "TECHNICIAN", "ADMIN", "SUPERADMIN")
                        .requestMatchers("/api/**").permitAll()
                        .requestMatchers("/admin-register").permitAll()
                        .requestMatchers("/technician-register").permitAll()
                        .requestMatchers("/homepage").permitAll().requestMatchers("/customerhistory/**").hasAnyRole("CUSTOMER", "TECHNICIAN", "ADMIN", "SUPERADMIN")
                        .requestMatchers(
                                antMatcher("/js/**"),
                                antMatcher("/css/**"),
                                antMatcher("/images/**"),
                                antMatcher("/webjars/**")).permitAll()
                        .anyRequest().authenticated())
                .formLogin(login -> login
                                .loginPage("/login")
                                .permitAll()
                                .successHandler((request, response, authentication) -> {
                                    var authorities = authentication.getAuthorities();
                                    String redirectUrl = "/";

                                    if (authorities.stream().anyMatch(a -> a.getAuthority().equals("ROLE_SUPERADMIN"))) {
                                        redirectUrl = "/admins/user-list";
                                    } else if (authorities.stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))) {
                                        redirectUrl = "/admins/dashboard";
                                    } else if (authorities.stream().anyMatch(a -> a.getAuthority().equals("ROLE_TECHNICIAN"))) {
                                        redirectUrl = "/technicians/main-page";
                                    } else if (authorities.stream().anyMatch(a -> a.getAuthority().equals("ROLE_CUSTOMER"))) {
                                        redirectUrl = "/customers/main-page";
                                    }

                                    response.sendRedirect(redirectUrl);
                                })
                )
                .build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}