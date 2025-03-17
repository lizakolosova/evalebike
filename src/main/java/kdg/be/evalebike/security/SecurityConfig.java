//package kdg.be.evalebike.security;
//
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//
//import org.springframework.http.HttpStatus;
//import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
//import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
//import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
//import org.springframework.security.web.SecurityFilterChain;
//import org.springframework.security.config.annotation.web.builders.HttpSecurity;
//
//import static org.springframework.security.web.util.matcher.AntPathRequestMatcher.antMatcher;
//
//@Configuration
//@EnableWebSecurity
//public class SecurityConfig {
//    @Bean
//    SecurityFilterChain securityFilterChain(final HttpSecurity security) throws Exception {
//        return security
//                .authorizeHttpRequests(auth -> auth
//                        .requestMatchers("/login", "/register").permitAll()
//                        .requestMatchers("/admins/**").hasAnyRole("ADMIN", "SUPERADMIN")
//                        .requestMatchers("/admins").hasAnyRole("ADMIN", "SUPERADMIN")
//                        .requestMatchers("/technicians/**").hasRole("TECHNICIAN")
//                        .requestMatchers("/superadmins/**").hasRole("SUPERADMIN")
//                        .requestMatchers("/customers/**").hasRole("CUSTOMER")
//                        .requestMatchers(
//                                antMatcher("/js/**"),
//                                antMatcher("/css/**"),
//                                antMatcher("/webjars/**")).permitAll()
//                        .anyRequest().authenticated())
//                .exceptionHandling(
//                        exceptionHandling -> exceptionHandling.authenticationEntryPoint((request, response, authException) -> {
//                            if (request.getRequestURI().startsWith("/api")) {
//                                response.setStatus(HttpStatus.FORBIDDEN.value());
//                            } else {
//                                response.sendRedirect("/login");
//                            }
//                        }))
//                .csrf(AbstractHttpConfigurer::disable)
//                .formLogin(login -> login
//                        .loginPage("/login")
//                        .permitAll()
//                        .successHandler((request, response, authentication) -> {
//                            response.sendRedirect("/admins");
//                        })
//                )
//
//                .build();
//    }
//
//    @Bean
//    BCryptPasswordEncoder passwordEncoder() {
//        return new BCryptPasswordEncoder();
//    }
//}