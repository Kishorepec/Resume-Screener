# 🤖 AI-Powered Resume Screener — Java Spring Boot + AWS

A production-grade REST API that automatically screens and ranks resumes against a job description using AWS AI services.

## 🏗️ Architecture

```
POST /api/resumes/screen
        │
        ▼
S3  ──── stores resume PDF
        │
        ▼
AWS Textract  ──── extracts text from PDF
        │
        ▼
AWS Comprehend  ──── extracts key phrases from JD + resume
        │
        ▼
Scoring Engine  ──── calculates keyword match %
        │
        ▼
DynamoDB  ──── persists results (single-table design)
        │
        ▼
AWS SES  ──── emails result to candidate
```

## 🛠️ Tech Stack

| Layer | Technology |
|---|---|
| Language | Java 21 |
| Framework | Spring Boot 3.2 |
| Auth | Spring Security + JWT |
| PDF Extraction | AWS Textract |
| NLP / Keywords | AWS Comprehend |
| Storage | AWS S3 + DynamoDB |
| Email | AWS SES |

## 🚀 Getting Started

### Prerequisites
- Java 21
- Maven 3.9+
- AWS account with access to: Textract, Comprehend, DynamoDB, S3, SES

### Environment Variables

```bash
export AWS_ACCESS_KEY_ID=your_key
export AWS_SECRET_ACCESS_KEY=your_secret
export S3_BUCKET_NAME=your-bucket
export SES_SENDER_EMAIL=verified@youremail.com
export JWT_SECRET=your_32_char_secret_key_here_xxxx
```

### Run

```bash
mvn spring-boot:run
```

## 📡 API Endpoints

### Auth
```
POST /api/auth/login
Body: { "username": "admin", "password": "admin123" }
Returns: { "token": "eyJ..." }
```

### Jobs
```
POST /api/jobs
Headers: Authorization: Bearer <token>
Body: { "title": "Backend Engineer", "description": "We need Java Spring Boot AWS..." }
Returns: { "jobId": "uuid", "title": "..." }

GET /api/jobs/{jobId}
```

### Resume Screening
```
POST /api/resumes/screen
Headers: Authorization: Bearer <token>
Form-data:
  jobId         = <jobId from above>
  candidateName = John Doe
  email         = john@example.com
  resume        = <PDF file>

Returns: {
  "matchScore": 72.5,
  "recommendation": "STRONG_MATCH",
  "matchedKeywords": ["java", "spring boot", "aws"],
  "missingKeywords": ["kubernetes", "terraform"]
}

GET /api/resumes/results/{jobId}   — ranked list of all candidates
```

## 💡 Scoring Logic

1. Textract extracts raw text from the resume PDF
2. Comprehend extracts key phrases from both the JD and resume
3. Scoring: (JD keywords found in resume) / (total JD keywords) × 100
4. Recommendation thresholds: STRONG_MATCH ≥ 70% · GOOD_MATCH ≥ 40% · WEAK_MATCH < 40%

## ☁️ AWS Setup

**DynamoDB** — Create a table called `resume-screener` with:
- Partition key: `PK` (String)
- Sort key: `SK` (String)

**SES** — Verify your sender email in SES console before using email feature.
