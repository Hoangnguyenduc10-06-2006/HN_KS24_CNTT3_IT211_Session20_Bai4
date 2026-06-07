package com.re.session20.service;

import com.re.session20.model.dto.request.ProgressSummaryDTO;

public interface StudyService {
    ProgressSummaryDTO getMyProgress(Long studentId);
    String claimCertificate(Long studentId, Long courseId);
}