package com.kishore.resumescreener.service;

import com.kishore.resumescreener.model.Job;
import com.kishore.resumescreener.model.Resume;
import com.kishore.resumescreener.model.ScreeningResult;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.*;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DynamoDbService {

    private final DynamoDbClient dynamoDbClient;

    @Value("${aws.dynamodb.table}")
    private String table;

    // ── Job ──────────────────────────────────────────────────
    public void saveJob(Job job) {
        Map<String, AttributeValue> item = new HashMap<>();
        item.put("PK",          av("JOB#" + job.getJobId()));
        item.put("SK",          av("METADATA"));
        item.put("jobId",       av(job.getJobId()));
        item.put("title",       av(job.getTitle()));
        item.put("description", av(job.getDescription()));
        item.put("s3Key",       av(job.getS3Key()));
        item.put("createdAt",   av(Instant.now().toString()));
        dynamoDbClient.putItem(PutItemRequest.builder().tableName(table).item(item).build());
    }

    public Optional<Job> getJob(String jobId) {
        Map<String, AttributeValue> key = new HashMap<>();
        key.put("PK", av("JOB#" + jobId));
        key.put("SK", av("METADATA"));
        GetItemResponse resp = dynamoDbClient.getItem(
                GetItemRequest.builder().tableName(table).key(key).build());
        if (!resp.hasItem()) return Optional.empty();
        Map<String, AttributeValue> i = resp.item();
        Job job = new Job();
        job.setJobId(i.get("jobId").s());
        job.setTitle(i.get("title").s());
        job.setDescription(i.get("description").s());
        job.setS3Key(i.get("s3Key").s());
        job.setCreatedAt(i.get("createdAt").s());
        return Optional.of(job);
    }

    // ── Resume ───────────────────────────────────────────────
    public void saveResume(Resume resume) {
        Map<String, AttributeValue> item = new HashMap<>();
        item.put("PK",            av("JOB#" + resume.getJobId()));
        item.put("SK",            av("RESUME#" + resume.getResumeId()));
        item.put("resumeId",      av(resume.getResumeId()));
        item.put("jobId",         av(resume.getJobId()));
        item.put("candidateName", av(resume.getCandidateName()));
        item.put("email",         av(resume.getEmail()));
        item.put("s3Key",         av(resume.getS3Key()));
        item.put("createdAt",     av(Instant.now().toString()));
        dynamoDbClient.putItem(PutItemRequest.builder().tableName(table).item(item).build());
    }

    // ── ScreeningResult ──────────────────────────────────────
    public void saveResult(ScreeningResult result) {
        Map<String, AttributeValue> item = new HashMap<>();
        item.put("PK",             av("JOB#" + result.getJobId()));
        item.put("SK",             av("RESULT#" + result.getResumeId()));
        item.put("resultId",       av(UUID.randomUUID().toString()));
        item.put("jobId",          av(result.getJobId()));
        item.put("resumeId",       av(result.getResumeId()));
        item.put("candidateName",  av(result.getCandidateName()));
        item.put("email",          av(result.getEmail()));
        item.put("matchScore",     AttributeValue.builder().n(String.valueOf(result.getMatchScore())).build());
        item.put("recommendation", av(result.getRecommendation()));
        item.put("matchedKeywords",avList(result.getMatchedKeywords()));
        item.put("missingKeywords",avList(result.getMissingKeywords()));
        item.put("createdAt",      av(Instant.now().toString()));
        dynamoDbClient.putItem(PutItemRequest.builder().tableName(table).item(item).build());
    }

    public List<ScreeningResult> getResultsByJob(String jobId) {
        QueryResponse resp = dynamoDbClient.query(QueryRequest.builder()
                .tableName(table)
                .keyConditionExpression("PK = :pk AND begins_with(SK, :prefix)")
                .expressionAttributeValues(Map.of(
                        ":pk",     av("JOB#" + jobId),
                        ":prefix", av("RESULT#")
                ))
                .build());

        return resp.items().stream().map(i -> {
            ScreeningResult r = new ScreeningResult();
            r.setJobId(i.get("jobId").s());
            r.setResumeId(i.get("resumeId").s());
            r.setCandidateName(i.get("candidateName").s());
            r.setEmail(i.get("email").s());
            r.setMatchScore(Double.parseDouble(i.get("matchScore").n()));
            r.setRecommendation(i.get("recommendation").s());
            r.setMatchedKeywords(i.get("matchedKeywords").l().stream()
                    .map(AttributeValue::s).collect(Collectors.toList()));
            r.setMissingKeywords(i.get("missingKeywords").l().stream()
                    .map(AttributeValue::s).collect(Collectors.toList()));
            r.setCreatedAt(i.get("createdAt").s());
            return r;
        }).sorted(Comparator.comparingDouble(ScreeningResult::getMatchScore).reversed())
          .collect(Collectors.toList());
    }

    // ── Helpers ──────────────────────────────────────────────
    private AttributeValue av(String s) {
        return AttributeValue.builder().s(s).build();
    }

    private AttributeValue avList(List<String> list) {
        return AttributeValue.builder()
                .l(list.stream().map(this::av).collect(Collectors.toList()))
                .build();
    }
}
