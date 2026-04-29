package com.kishore.resumescreener.controller;

import com.kishore.resumescreener.model.ScreeningResult;
import com.kishore.resumescreener.service.DynamoDbService;
import com.kishore.resumescreener.service.ScreeningService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/resumes")
@RequiredArgsConstructor
public class ResumeController {

    private final ScreeningService screeningService;
    private final DynamoDbService  dynamoDbService;

    /**
     * POST /api/resumes/screen
     * Upload a resume PDF and screen it against a job.
     */
    @PostMapping("/screen")
    public ResponseEntity<?> screenResume(
            @RequestParam("jobId")         String jobId,
            @RequestParam("candidateName") String candidateName,
            @RequestParam("email")         String email,
            @RequestParam("resume")        MultipartFile resumeFile) {
        try {
            ScreeningResult result = screeningService.screenResume(
                    jobId, candidateName, email, resumeFile);
            return ResponseEntity.ok(result);
        } catch (IOException e) {
            return ResponseEntity.internalServerError()
                    .body("File processing error: " + e.getMessage());
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    /**
     * GET /api/resumes/results/{jobId}
     * Get all screening results for a job, ranked by match score.
     */
    @GetMapping("/results/{jobId}")
    public ResponseEntity<List<ScreeningResult>> getResults(@PathVariable String jobId) {
        return ResponseEntity.ok(dynamoDbService.getResultsByJob(jobId));
    }
}
