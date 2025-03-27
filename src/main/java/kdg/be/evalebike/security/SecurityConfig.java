package kdg.be.evalebike.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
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
                        .requestMatchers("/login", "/register").permitAll()
//                                                .requestMatchers("/api/admins/filter-customer").permitAll() //just for testing
//                        .requestMatchers("/admins/filter-customers").permitAll() // just for testing

                        .requestMatchers("/admins/**").hasAnyRole("ADMIN", "SUPERADMIN")
                        .requestMatchers("/admins").hasAnyRole("ADMIN", "SUPERADMIN")
                        .requestMatchers("/technicians/**").hasAnyRole("TECHNICIAN", "ADMIN", "SUPERADMIN")
                        .requestMatchers("/superadmins/**").hasRole("SUPERADMIN")
                        .requestMatchers("/customers/**").hasAnyRole("CUSTOMER", "TECHNICIAN", "ADMIN", "SUPERADMIN")
                        .requestMatchers("/api/**").permitAll()
                        .requestMatchers(
                                antMatcher("/js/**"),
                                antMatcher("/css/**"),
                                antMatcher("/webjars/**")).permitAll()
                        .anyRequest().authenticated())
                .exceptionHandling(
                        exceptionHandling -> exceptionHandling.authenticationEntryPoint((request, response, authException) -> {
                            if (request.getRequestURI().startsWith("/api")) {
                                response.setStatus(HttpStatus.FORBIDDEN.value());
                            } else {
                                response.sendRedirect("/login");
                            }
                        }))
                .csrf(AbstractHttpConfigurer::disable)
                .formLogin(login -> login
                        .loginPage("/login")
                        .permitAll()
                        .successHandler((request, response, authentication) -> {
                            var authorities = authentication.getAuthorities();
                            String redirectUrl = "/";

                            if (authorities.stream().anyMatch(a -> a.getAuthority().equals("ROLE_SUPERADMIN"))) {
                                redirectUrl = "/admins"; // here also idk
                            } else if (authorities.stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))) {
                                redirectUrl = "/admins/dashboard";
                            } else if (authorities.stream().anyMatch(a -> a.getAuthority().equals("ROLE_TECHNICIAN"))) {
                                redirectUrl = "/technicians/main-page";
                            } //else if (authorities.stream().anyMatch(a -> a.getAuthority().equals("ROLE_CUSTOMER"))) {
//                                redirectUrl = "/admins"; //like this for now because idk what I should put there
//                            }

                            response.sendRedirect(redirectUrl);
                        })
                )
                .build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
        System.out.println("PasswordEncoder bean created: " + passwordEncoder);
        return passwordEncoder;
    }
}