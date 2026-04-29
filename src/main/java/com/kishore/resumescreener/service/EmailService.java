package com.kishore.resumescreener.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.ses.SesClient;
import software.amazon.awssdk.services.ses.model.*;

@Service
@RequiredArgsConstructor
public class EmailService {

    private final SesClient sesClient;

    @Value("${aws.ses.sender}")
    private String sender;

    public void sendScreeningReport(String toEmail,
                                    String candidateName,
                                    String jobTitle,
                                    double score,
                                    String recommendation) {
        String subject = "Resume Screening Result — " + jobTitle;
        String body = String.format("""
                Hi %s,

                Your resume has been screened for the position: %s

                Match Score   : %.1f%%
                Recommendation: %s

                %s

                Regards,
                AI Resume Screener
                """,
                candidateName, jobTitle, score, recommendation,
                recommendation.equals("STRONG_MATCH")
                        ? "🎉 Great news! You are a strong match for this role."
                        : recommendation.equals("GOOD_MATCH")
                        ? "👍 You are a good candidate. Consider highlighting more relevant skills."
                        : "📝 Consider tailoring your resume more closely to the job description."
        );

        sesClient.sendEmail(SendEmailRequest.builder()
                .source(sender)
                .destination(Destination.builder().toAddresses(toEmail).build())
                .message(Message.builder()
                        .subject(Content.builder().data(subject).build())
                        .body(Body.builder()
                                .text(Content.builder().data(body).build())
                                .build())
                        .build())
                .build());
    }
}
