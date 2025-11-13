package com.example.scheduler.mapper;

import com.example.scheduler.dto.JobCreateRequest;
import com.example.scheduler.dto.JobResponse;
import com.example.scheduler.entity.Job;

public final class JobMapper {
    private JobMapper() {}

    public static Job toEntity(JobCreateRequest req) {
        return Job.builder()
                .name(req.getName())
                .description(req.getDescription())
                .jobType(req.getJobType())
                .cronExpression(req.getCronExpression())
                .intervalSeconds(req.getIntervalSeconds())
                .payload(req.getPayload())
                .enabled(true)
                .build();
    }

    public static JobResponse toDto(Job job) {
        return JobResponse.builder()
                .id(job.getId())
                .name(job.getName())
                .description(job.getDescription())
                .jobType(job.getJobType())
                .cronExpression(job.getCronExpression())
                .intervalSeconds(job.getIntervalSeconds())
                .lastRun(job.getLastRun())
                .nextRun(job.getNextRun())
                .payload(job.getPayload())
                .enabled(job.isEnabled())
                .createdAt(job.getCreatedAt())
                .updatedAt(job.getUpdatedAt())
                .build();
    }
}
