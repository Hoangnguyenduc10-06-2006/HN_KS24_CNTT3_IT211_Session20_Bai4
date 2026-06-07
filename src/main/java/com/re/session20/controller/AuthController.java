package com.re.session20.controller;

import com.re.session20.model.dto.request.LoginRequest;
import com.re.session20.model.dto.response.TokenResponse;
import com.re.session20.model.entity.Student;
import com.re.session20.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/elearning/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<TokenResponse> login(@RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/refresh")
    public ResponseEntity<TokenResponse> refresh(@RequestBody Map<String, String> body) {
        return ResponseEntity.ok(authService.refresh(body.get("refresh_token")));
    }

    @PostMapping("/logout")
    public ResponseEntity<String> logout() {
        Student currentStudent = (Student) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        authService.logout(currentStudent.getId());
        SecurityContextHolder.clearContext();
        return ResponseEntity.ok("Đăng xuất thành công, phiên làm việc đã kết thúc.");
    }
}