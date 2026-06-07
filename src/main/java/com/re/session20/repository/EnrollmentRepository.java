package com.re.session20.repository;

import com.re.session20.model.entity.Enrollment;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {
    @EntityGraph(attributePaths = {"course"})
    List<Enrollment> findAllByStudentId(Long studentId);

    @EntityGraph(attributePaths = {"course", "student"})
    Optional<Enrollment> findByStudentIdAndCourseId(Long studentId, Long courseId);
}