package com.kishore.resumescreener.model;

import lombok.Data;

@Data
public class Resume {
    private String resumeId;
    private String jobId;
    private String candidateName;
    private String email;
    private String s3Key;
    private String extractedText;
    private String createdAt;
}
