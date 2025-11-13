package com.example.scheduler.service;

import com.example.scheduler.dto.JobCreateRequest;
import com.example.scheduler.dto.JobResponse;
import com.example.scheduler.entity.Job;
import com.example.scheduler.exception.NotFoundException;
import com.example.scheduler.mapper.JobMapper;
import com.example.scheduler.repository.JobRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class JobServiceImpl implements JobService {

    private final JobRepository repository;
    private final JobSchedulerService schedulerService;

    public JobServiceImpl(JobRepository repository, JobSchedulerService schedulerService) {
        this.repository = repository;
        this.schedulerService = schedulerService;
    }

    @Override
    public List<JobResponse> listJobs() {
        return repository.findAll().stream()
                .map(JobMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public JobResponse getJob(UUID id) {
        Job e = repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Job not found: " + id));
        return JobMapper.toDto(e);
    }

    @Override
    public JobResponse createJob(JobCreateRequest request) {
        if ((request.getCronExpression() == null || request.getCronExpression().isBlank())
                && request.getIntervalSeconds() == null) {
            throw new IllegalArgumentException("Provide cronExpression or intervalSeconds");
        }

        Job e = JobMapper.toEntity(request);
        e = repository.save(e);

        schedulerService.schedule(e);

        e.setNextRun(OffsetDateTime.now().plusSeconds(
                e.getIntervalSeconds() != null ? e.getIntervalSeconds() : 0));
        repository.save(e);

        return JobMapper.toDto(e);
    }
}
