package com.re.session20.security.jwt;

import com.re.session20.model.entity.Student;
import com.re.session20.model.entity.StudentToken;
import com.re.session20.repository.StudentRepository;
import com.re.session20.repository.StudentTokenRepository;
import com.re.session20.security.JwtProvider;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;

@Component
@RequiredArgsConstructor
@Slf4j
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtProvider jwtProvider;
    private final StudentRepository studentRepository;
    private final StudentTokenRepository tokenRepository;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        final String authHeader = request.getHeader("Authorization");
        final String jwt;
        final String email;

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        jwt = authHeader.substring(7);
        try {
            email = jwtProvider.extractEmail(jwt);
            if (email != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                Student student = studentRepository.findByEmail(email).orElse(null);

                if (student != null && jwtProvider.isTokenValid(jwt, student.getEmail())) {

                    boolean isTokenRevoked = tokenRepository.findByTokenString(jwt)
                            .map(StudentToken::isRevoked)
                            .orElse(true);

                    if (!isTokenRevoked) {
                        UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                                student, null, Collections.emptyList()
                        );
                        authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                        SecurityContextHolder.getContext().setAuthentication(authToken);
                    } else {
                        log.warn("Token này đã bị thu hồi (Revoked) do sinh viên đăng xuất.");
                    }
                }
            }
        } catch (Exception e) {
            log.error("Xác thực JWT lỗi: {}", e.getMessage());
        }

        filterChain.doFilter(request, response);
    }
}