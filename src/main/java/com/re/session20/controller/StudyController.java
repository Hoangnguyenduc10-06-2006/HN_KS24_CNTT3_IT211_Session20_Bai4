package com.re.session20.controller;

import com.re.session20.model.dto.request.ProgressSummaryDTO;
import com.re.session20.model.entity.Student;
import com.re.session20.service.StudyService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/elearning/study")
@RequiredArgsConstructor
public class StudyController {

    private final StudyService studyService;

    @GetMapping("/my-progress")
    public ResponseEntity<ProgressSummaryDTO> getMyProgress() {
        Student currentStudent = (Student) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return ResponseEntity.ok(studyService.getMyProgress(currentStudent.getId()));
    }

    @PostMapping("/{courseId}/claim-certificate")
    public ResponseEntity<Map<String, String>> claimCertificate(@PathVariable Long courseId) {
        Student currentStudent = (Student) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        String certUrl = studyService.claimCertificate(currentStudent.getId(), courseId);
        return ResponseEntity.ok(Map.of(
                "message", "Cấp chứng chỉ điện tử thành công!",
                "certificate_url", certUrl
        ));
    }
}