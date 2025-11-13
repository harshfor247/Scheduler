package com.example.scheduler.service;

import com.example.scheduler.entity.Job;
import com.example.scheduler.repository.JobRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;
import org.springframework.stereotype.Component;

import java.time.OffsetDateTime;
import java.util.*;
import java.util.concurrent.ScheduledFuture;

@Component
public class JobSchedulerService {

    private final ThreadPoolTaskScheduler taskScheduler;
    private final Map<UUID, ScheduledFuture<?>> scheduledMap = new HashMap<>();
    private final JobRepository jobRepository;

    public JobSchedulerService(JobRepository jobRepository) {
        this.jobRepository = jobRepository;
        this.taskScheduler = new ThreadPoolTaskScheduler();
        this.taskScheduler.setPoolSize(10);
        this.taskScheduler.setThreadNamePrefix("job-scheduler-");
        this.taskScheduler.initialize();
    }

    @PostConstruct
    public void init() {
        jobRepository.findAll().stream()
                .filter(Job::isEnabled)
                .forEach(this::schedule);
    }

    public void schedule(Job job) {
        ScheduledFuture<?> existing = scheduledMap.remove(job.getId());
        if (existing != null && !existing.isCancelled()) existing.cancel(false);

        Runnable task = () -> {
            OffsetDateTime runAt = OffsetDateTime.now();
            job.setLastRun(runAt);
            if (job.getIntervalSeconds() != null && job.getIntervalSeconds() > 0) {
                job.setNextRun(runAt.plusSeconds(job.getIntervalSeconds()));
            }
            jobRepository.save(job);
            System.out.println("Executing job " + job.getId() + " - " + job.getName() + " at " + runAt);
        };

        if (job.getIntervalSeconds() != null && job.getIntervalSeconds() > 0) {
            ScheduledFuture<?> sf = taskScheduler.scheduleAtFixedRate(task, job.getIntervalSeconds() * 1000L);
            scheduledMap.put(job.getId(), sf);
        } else if (job.getCronExpression() != null && !job.getCronExpression().isBlank()) {
            try {
                org.springframework.scheduling.support.CronTrigger cronTrigger =
                        new org.springframework.scheduling.support.CronTrigger(job.getCronExpression());
                ScheduledFuture<?> sf = taskScheduler.schedule(task, cronTrigger);
                scheduledMap.put(job.getId(), sf);
            } catch (Exception ex) {
                System.err.println("Invalid cron for job " + job.getId() + ": " + ex.getMessage());
            }
        }
    }

    public void cancel(UUID id) {
        ScheduledFuture<?> existing = scheduledMap.remove(id);
        if (existing != null) existing.cancel(false);
    }
}
