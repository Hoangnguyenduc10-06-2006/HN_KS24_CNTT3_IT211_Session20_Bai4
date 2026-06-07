package com.re.session20.repository;

import com.re.session20.model.entity.StudentToken;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface StudentTokenRepository extends JpaRepository<StudentToken, Long> {
    Optional<StudentToken> findByTokenString(String tokenString);
    List<StudentToken> findAllByStudentIdAndIsRevokedFalse(Long studentId);
}