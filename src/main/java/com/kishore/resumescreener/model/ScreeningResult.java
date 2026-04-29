package com.kishore.resumescreener.model;

import lombok.Data;
import java.util.List;

@Data
public class ScreeningResult {
    private String resultId;
    private String jobId;
    private String resumeId;
    private String candidateName;
    private String email;
    private double matchScore;
    private List<String> matchedKeywords;
    private List<String> missingKeywords;
    private String recommendation;   // STRONG_MATCH / GOOD_MATCH / WEAK_MATCH
    private String createdAt;
}
