package com.kishore.resumescreener.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.comprehend.ComprehendClient;
import software.amazon.awssdk.services.comprehend.model.DetectKeyPhrasesRequest;
import software.amazon.awssdk.services.comprehend.model.DetectKeyPhrasesResponse;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ComprehendService {

    private final ComprehendClient comprehendClient;

    /**
     * Extract key phrases from text using AWS Comprehend.
     * Truncates to 5000 chars — Comprehend's per-request limit.
     */
    public List<String> extractKeyPhrases(String text) {
        String truncated = text.length() > 5000 ? text.substring(0, 5000) : text;

        DetectKeyPhrasesRequest request = DetectKeyPhrasesRequest.builder()
                .text(truncated)
                .languageCode("en")
                .build();

        DetectKeyPhrasesResponse response = comprehendClient.detectKeyPhrases(request);

        return response.keyPhrases().stream()
                .map(kp -> kp.text().toLowerCase().trim())
                .distinct()
                .collect(Collectors.toList());
    }
}
