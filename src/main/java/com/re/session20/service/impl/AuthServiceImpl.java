package com.re.session20.service.impl;

import com.re.session20.model.dto.request.LoginRequest;
import com.re.session20.model.dto.response.TokenResponse;
import com.re.session20.model.entity.Student;
import com.re.session20.model.entity.StudentToken;
import com.re.session20.repository.StudentRepository;
import com.re.session20.repository.StudentTokenRepository;
import com.re.session20.security.JwtProvider;
import com.re.session20.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final StudentRepository studentRepository;
    private final StudentTokenRepository tokenRepository;
    private final JwtProvider jwtProvider;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public TokenResponse login(LoginRequest request) {
        Student student = studentRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("Email hoặc mật khẩu không chính xác"));

        if (!passwordEncoder.matches(request.getPassword(), student.getPassword())) {
            throw new RuntimeException("Email hoặc mật khẩu không chính xác");
        }

        String accessToken = jwtProvider.generateToken(student.getEmail());
        String refreshToken = jwtProvider.generateRefreshToken(student.getEmail());


        StudentToken tokenEntity = StudentToken.builder()
                .tokenString(accessToken)
                .isRevoked(false)
                .isExpired(false)
                .student(student)
                .build();
        tokenRepository.save(tokenEntity);

        return new TokenResponse(accessToken, refreshToken);
    }

    @Override
    @Transactional
    public TokenResponse refresh(String refreshToken) {
        String email = jwtProvider.extractEmail(refreshToken);
        Student student = studentRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Sinh viên không tồn tại"));

        String newAccessToken = jwtProvider.generateToken(student.getEmail());


        StudentToken tokenEntity = StudentToken.builder()
                .tokenString(newAccessToken)
                .isRevoked(false)
                .isExpired(false)
                .student(student)
                .build();
        tokenRepository.save(tokenEntity);

        return new TokenResponse(newAccessToken, refreshToken);
    }

    @Override
    @Transactional
    public void logout(Long studentId) {
        List<StudentToken> activeTokens = tokenRepository.findAllByStudentIdAndIsRevokedFalse(studentId);
        activeTokens.stream().forEach(t -> t.setRevoked(true));
        tokenRepository.saveAll(activeTokens);
    }
}