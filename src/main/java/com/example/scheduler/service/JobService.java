package com.example.scheduler.service;

import com.example.scheduler.dto.JobCreateRequest;
import com.example.scheduler.dto.JobResponse;

import java.util.List;
import java.util.UUID;

public interface JobService {
    List<JobResponse> listJobs();
    JobResponse getJob(UUID id);
    JobResponse createJob(JobCreateRequest request);
}
