package com.re.session20.model.dto.request;


import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class CertificateRequest {
    private String studentName;
    private String courseTitle;
}