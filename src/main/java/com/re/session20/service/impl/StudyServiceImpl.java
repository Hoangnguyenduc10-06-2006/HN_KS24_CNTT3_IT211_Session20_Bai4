package com.re.session20.service.impl;


import com.re.session20.model.client.CertificateClient;
import com.re.session20.model.custom_exception.CourseNotCompletedException;
import com.re.session20.model.dto.request.CertificateRequest;
import com.re.session20.model.dto.request.CertificateResponse;
import com.re.session20.model.dto.request.ProgressSummaryDTO;
import com.re.session20.model.entity.Enrollment;
import com.re.session20.repository.EnrollmentRepository;
import com.re.session20.service.StudyService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StudyServiceImpl implements StudyService {

    private final EnrollmentRepository enrollmentRepository;
    private final CertificateClient certificateClient;

    @Override
    @Transactional(readOnly = true)
    public ProgressSummaryDTO getMyProgress(Long studentId) {

        List<Enrollment> enrollments = enrollmentRepository.findAllByStudentId(studentId);

        int totalLessonsCompleted = enrollments.stream()
                .mapToInt(Enrollment::getLessonsCompleted)
                .sum();


        List<String> graduatedCourses = enrollments.stream()
                .filter(e -> e.getLessonsCompleted() >= e.getCourse().getTotalLessons())
                .map(e -> e.getCourse().getTitle())
                .collect(Collectors.toList());

        return ProgressSummaryDTO.builder()
                .totalLessonsCompleted(totalLessonsCompleted)
                .graduatedCourses(graduatedCourses)
                .build();
    }

    @Override
    @Transactional
    public String claimCertificate(Long studentId, Long courseId) {
        Enrollment enrollment = enrollmentRepository.findByStudentIdAndCourseId(studentId, courseId)
                .orElseThrow(() -> new RuntimeException("Bạn chưa đăng ký khóa học này."));

        if (enrollment.getLessonsCompleted() < enrollment.getCourse().getTotalLessons()) {
            throw new CourseNotCompletedException("Khóa học chưa hoàn thành! Không thể cấp chứng chỉ.");
        }


        CertificateRequest request = CertificateRequest.builder()
                .studentName(enrollment.getStudent().getFullName())
                .courseTitle(enrollment.getCourse().getTitle())
                .build();

        CertificateResponse response = certificateClient.issueCertificate(request);
        return response.getCertificateUrl();
    }
}