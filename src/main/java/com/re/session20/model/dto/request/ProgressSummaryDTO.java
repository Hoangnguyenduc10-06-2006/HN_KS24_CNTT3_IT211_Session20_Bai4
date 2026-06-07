package com.re.session20.model.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;
import java.util.List;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ProgressSummaryDTO {
    @JsonProperty("total_lessons_completed")
    private int totalLessonsCompleted;

    @JsonProperty("graduated_courses")
    private List<String> graduatedCourses;
}