package com.kishore.resumescreener.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.textract.TextractClient;
import software.amazon.awssdk.services.textract.model.*;

import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TextractService {

    private final TextractClient textractClient;

    @Value("${aws.s3.bucket}")
    private String bucket;

    /**
     * Extract all text from a PDF stored in S3 using AWS Textract.
     */
    public String extractText(String s3Key) {
        DetectDocumentTextRequest request = DetectDocumentTextRequest.builder()
                .document(Document.builder()
                        .s3Object(S3Object.builder()
                                .bucket(bucket)
                                .name(s3Key)
                                .build())
                        .build())
                .build();

        DetectDocumentTextResponse response = textractClient.detectDocumentText(request);

        return response.blocks().stream()
                .filter(block -> block.blockType() == BlockType.LINE)
                .map(Block::text)
                .collect(Collectors.joining(" "));
    }
}
