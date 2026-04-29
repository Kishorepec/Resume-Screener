package com.kishore.resumescreener.model;

import lombok.Data;

@Data
public class Job {
    private String jobId;
    private String title;
    private String description;
    private String s3Key;
    private String createdAt;
}
