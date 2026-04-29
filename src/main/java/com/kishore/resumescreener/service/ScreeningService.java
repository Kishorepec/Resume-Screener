package com.kishore.resumescreener.service;

import com.kishore.resumescreener.model.Job;
import com.kishore.resumescreener.model.Resume;
import com.kishore.resumescreener.model.ScreeningResult;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ScreeningService {

    private final S3Service        s3Service;
    private final TextractService  textractService;
    private final ComprehendService comprehendService;
    private final ScoringService   scoringService;
    private final DynamoDbService  dynamoDbService;
    private final EmailService     emailService;

    /**
     * Full pipeline:
     * Upload resume → Textract extract text → Comprehend extract keywords
     * → Score against JD keywords → Save to DynamoDB → Send email
     */
    public ScreeningResult screenResume(String jobId,
                                        String candidateName,
                                        String email,
                                        MultipartFile resumeFile) throws IOException {
        // 1. Get JD from DynamoDB
        Job job = dynamoDbService.getJob(jobId)
                .orElseThrow(() -> new RuntimeException("Job not found: " + jobId));

        // 2. Upload resume to S3
        String resumeS3Key = s3Service.uploadFile(resumeFile, "resumes/" + jobId);

        // 3. Extract text from resume via Textract
        String resumeText = textractService.extractText(resumeS3Key);

        // 4. Extract keywords from JD and resume via Comprehend
        List<String> jdKeywords     = comprehendService.extractKeyPhrases(job.getDescription());
        List<String> resumeKeywords = comprehendService.extractKeyPhrases(resumeText);

        // 5. Score
        String resumeId = UUID.randomUUID().toString();
        ScreeningResult result = scoringService.score(
                resumeId, jobId, candidateName, email, jdKeywords, resumeKeywords);

        // 6. Persist resume + result
        Resume resume = new Resume();
        resume.setResumeId(resumeId);
        resume.setJobId(jobId);
        resume.setCandidateName(candidateName);
        resume.setEmail(email);
        resume.setS3Key(resumeS3Key);
        dynamoDbService.saveResume(resume);
        dynamoDbService.saveResult(result);

        // 7. Send email report
        try {
            emailService.sendScreeningReport(
                    email, candidateName, job.getTitle(),
                    result.getMatchScore(), result.getRecommendation());
        } catch (Exception e) {
            // Email failure shouldn't fail the whole request
            System.err.println("Email send failed: " + e.getMessage());
        }

        return result;
    }
}
