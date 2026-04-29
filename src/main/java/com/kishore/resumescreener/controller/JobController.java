package com.kishore.resumescreener.controller;

import com.kishore.resumescreener.model.Job;
import com.kishore.resumescreener.service.DynamoDbService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/jobs")
@RequiredArgsConstructor
public class JobController {

    private final DynamoDbService dynamoDbService;

    @PostMapping
    public ResponseEntity<?> createJob(@RequestBody Map<String, String> body) {
        Job job = new Job();
        job.setJobId(UUID.randomUUID().toString());
        job.setTitle(body.get("title"));
        job.setDescription(body.get("description"));
        job.setS3Key("");
        dynamoDbService.saveJob(job);
        return ResponseEntity.ok(Map.of(
                "message", "Job created successfully",
                "jobId",   job.getJobId(),
                "title",   job.getTitle()
        ));
    }

    @GetMapping("/{jobId}")
    public ResponseEntity<?> getJob(@PathVariable String jobId) {
        return dynamoDbService.getJob(jobId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
