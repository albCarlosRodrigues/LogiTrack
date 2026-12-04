package br.com.logitrack.security;

import com.nimbusds.jose.JOSEException;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.text.ParseException;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.filter.OncePerRequestFilter;

@Configuration
@EnableMethodSecurity
@Import(ApiErrors.class)
public class SecurityConfig {
    @Bean
    SecurityFilterChain api(HttpSecurity http, @Value("${jwt.secret}") String secret,
                            @Value("${internal.key:}") String key) throws Exception {
        Tokens tokens = new Tokens(secret);
        var filter = new OncePerRequestFilter() {
            @Override
            protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res,
                                            FilterChain chain) throws IOException, ServletException {
                String auth = req.getHeader("Authorization");
                String supplied = req.getHeader("X-Service-Key");
                if (req.getRequestURI().startsWith("/internal/") && supplied != null && !key.isBlank()
                        && MessageDigest.isEqual(key.getBytes(StandardCharsets.UTF_8),
                                                  supplied.getBytes(StandardCharsets.UTF_8))) {
                    identify(new Actor(0, "SERVICE"));
                } else if (auth != null && auth.startsWith("Bearer ")) {
                    try {
                        identify(tokens.verify(auth.substring(7)));
                    } catch (ParseException | JOSEException | IllegalArgumentException e) {
                        res.setStatus(401);
                        return;
                    }
                }
                chain.doFilter(req, res);
            }

            private void identify(Actor actor) {
                var roles = List.of(new SimpleGrantedAuthority("ROLE_" + actor.role()));
                SecurityContextHolder.getContext().setAuthentication(
                        new UsernamePasswordAuthenticationToken(actor, null, roles));
            }
        };
        return http.csrf(c -> c.disable())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(a -> a
                        .requestMatchers("/auth/login", "/swagger-ui.html", "/webjars/**",
                                         "/openapi.json", "/error").permitAll()
                        .requestMatchers("/internal/**").hasRole("SERVICE")
                        .anyRequest().authenticated())
                .exceptionHandling(e -> e.authenticationEntryPoint((r, s, ex) -> s.setStatus(401))
                        .accessDeniedHandler((r, s, ex) -> s.setStatus(403)))
                .addFilterBefore(filter, UsernamePasswordAuthenticationFilter.class).build();
    }
}
