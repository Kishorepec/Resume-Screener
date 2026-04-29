package com.kishore.resumescreener.service;

import com.kishore.resumescreener.model.ScreeningResult;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class ScoringService {

    /**
     * Score a resume against a job description.
     * Match % = (matched JD keywords found in resume) / (total JD keywords) * 100
     */
    public ScreeningResult score(String resumeId,
                                  String jobId,
                                  String candidateName,
                                  String email,
                                  List<String> jdKeywords,
                                  List<String> resumeKeywords) {

        List<String> matched = new ArrayList<>();
        List<String> missing = new ArrayList<>();

        for (String jdKw : jdKeywords) {
            boolean found = resumeKeywords.stream()
                    .anyMatch(rKw -> rKw.contains(jdKw) || jdKw.contains(rKw));
            if (found) matched.add(jdKw);
            else        missing.add(jdKw);
        }

        double score = jdKeywords.isEmpty() ? 0
                : Math.round((matched.size() * 100.0 / jdKeywords.size()) * 10.0) / 10.0;

        String recommendation;
        if      (score >= 70) recommendation = "STRONG_MATCH";
        else if (score >= 40) recommendation = "GOOD_MATCH";
        else                  recommendation = "WEAK_MATCH";

        ScreeningResult result = new ScreeningResult();
        result.setResumeId(resumeId);
        result.setJobId(jobId);
        result.setCandidateName(candidateName);
        result.setEmail(email);
        result.setMatchScore(score);
        result.setMatchedKeywords(matched);
        result.setMissingKeywords(missing);
        result.setRecommendation(recommendation);
        return result;
    }
}
