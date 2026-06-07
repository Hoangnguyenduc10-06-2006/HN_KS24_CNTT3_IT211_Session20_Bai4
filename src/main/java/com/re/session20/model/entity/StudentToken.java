package com.re.session20.model.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "student_token")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class StudentToken {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "token_string", length = 512, nullable = false)
    private String tokenString;

    @Column(name = "is_revoked")
    private boolean isRevoked;

    @Column(name = "is_expired")
    private boolean isExpired;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id")
    private Student student;
}