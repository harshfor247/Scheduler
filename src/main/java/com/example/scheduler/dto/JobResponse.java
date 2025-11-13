package com.example.scheduler.dto;

import lombok.*;

import java.time.OffsetDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JobResponse {
    private UUID id;
    private String name;
    private String description;
    private String jobType;
    private String cronExpression;
    private Integer intervalSeconds;
    private OffsetDateTime lastRun;
    private OffsetDateTime nextRun;
    private String payload;
    private boolean enabled;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
}
