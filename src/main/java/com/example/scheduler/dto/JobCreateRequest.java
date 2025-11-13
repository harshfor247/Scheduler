package com.example.scheduler.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JobCreateRequest {
    @NotBlank
    private String name;

    private String description;

    @NotBlank
    private String jobType;

    private String cronExpression;
    private Integer intervalSeconds;

    private String payload;
}
