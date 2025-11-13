package com.example.scheduler.controller;

import com.example.scheduler.dto.JobCreateRequest;
import com.example.scheduler.dto.JobResponse;
import com.example.scheduler.service.JobService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/jobs")
public class JobController {

    private final JobService jobService;

    public JobController(JobService jobService) {
        this.jobService = jobService;
    }

    @GetMapping("/all")
    public ResponseEntity<List<JobResponse>> listJobs() {
        return ResponseEntity.ok(jobService.listJobs());
    }

    @GetMapping("/{id}")
    public ResponseEntity<JobResponse> getJob(@PathVariable("id") UUID id) {
        return ResponseEntity.ok(jobService.getJob(id));
    }

    @PostMapping("/create")
    public ResponseEntity<JobResponse> createJob(@Valid @RequestBody JobCreateRequest req) {
        JobResponse created = jobService.createJob(req);
        return ResponseEntity.ok(created);
    }
}
