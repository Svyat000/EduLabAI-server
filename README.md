EduLab AI Server
A robust Ktor-based backend server for the EduLab AI educational platform. This server provides RESTful APIs for managing users, assignments, submissions, and integrates with Mistral AI for code analysis and grading.

🚀 Features
Authentication & Authorization
JWT-based authentication with role-based access control

Secure password hashing using BCrypt

User roles: Student and Teacher

Core Functionality
User Management: Registration, login, profile management

Group Management: Create and manage student groups

Subject Management: Organize courses and subjects

Assignment System: Create, update, and manage assignments

Submission Handling: Code submission with AI analysis

Grading System: Teacher grading with AI-assisted insights

AI Integration
Mistral AI Integration: Automated code analysis and feedback

Smart Grading: AI-powered submission evaluation

Code Quality Assessment: Detailed code analysis reports

🛠 Tech Stack
Framework: Ktor 3.2.3

Language: Kotlin

Database: SQLite with Exposed ORM

Authentication: JWT with Auth0

AI Integration: Mistral AI API

Serialization: Kotlinx Serialization

Logging: Logback

HTTP Client: Ktor Client with Apache engine

📋 Prerequisites
Java 17 or higher

Kotlin 1.9.0+

Mistral AI API key

⚙️ Installation & Setup
Clone the repository

bash
git clone https://github.com/Svyat000/EduLabAI-server.git
cd EduLabAI-server
Set up environment variables
Create a .env file or set the following environment variables:

bash
export JWT_SECRET="your-super-secret-jwt-key-minimum-32-chars"
export MISTRAL_API_KEY="your-mistral-ai-api-key"
Build the application

bash
./gradlew build
Run the server

bash
./gradlew run
Or build a fat JAR:

bash
./gradlew buildFatJar
java -jar build/libs/EduLabAI-server-all.jar
🔧 Configuration
Application Configuration (application.yaml)
yaml
ktor:
  deployment:
    port: 8080
  jwt:
    audience: "jwt-audience"
    issuer: "http://0.0.0.0:8080/"
Required Environment Variables
JWT_SECRET: Secret key for JWT token signing (min 32 characters)

MISTRAL_API_KEY: Your Mistral AI API key

📡 API Endpoints
Authentication
POST /auth/register - User registration

POST /auth/login - User login

Users
GET /users - Get all users (Teachers only)

GET /users/{id} - Get user by ID

PUT /users/{id} - Update user

DELETE /users/{id} - Delete user (Teachers only)

Assignments
POST /assignments - Create assignment (Teachers only)

GET /assignments - Get all assignments

GET /assignments/{id} - Get assignment by ID

PUT /assignments/{id} - Update assignment (Teachers only)

DELETE /assignments/{id} - Delete assignment (Teachers only)

GET /my-assignments - Get teacher's assignments

Submissions
POST /check-code - Analyze code with AI (Students only)

POST /assignments/{id}/submit - Submit assignment (Students only)

GET /assignments/{id}/submissions - Get assignment submissions (Teachers only)

POST /submissions/{id}/grade - Grade submission (Teachers only)

GET /my-submissions - Get student's submissions

Groups
POST /groups - Create group (Teachers only)

GET /groups - Get all groups

GET /groups/{id} - Get group by ID

PUT /groups/{id} - Update group (Teachers only)

DELETE /groups/{id} - Delete group (Teachers only)

Subjects
POST /subjects - Create subject (Teachers only)

GET /subjects - Get all subjects

GET /subjects/{id} - Get subject by ID

GET /my-subjects - Get teacher's subjects

🗄 Database Schema
The application uses SQLite with the following main tables:

users: User accounts and profiles

groups: Student groups

subjects: Course subjects

assignments: Learning assignments

submissions: Student code submissions

🤖 AI Integration
Mistral AI Features
Code Analysis: Automated code quality assessment

Intelligent Feedback: Detailed suggestions for improvement

Grading Assistance: AI-powered grading recommendations

Example AI Analysis
The AI provides:

Code correctness evaluation

Best practices assessment

Performance suggestions

Security considerations

🔒 Security Features
JWT Token Validation with expiration

Role-based Access Control (RBAC)

Password Hashing with BCrypt

Input Validation and sanitization

SQL Injection Prevention through Exposed ORM

🧪 Testing
Run tests with:

bash
./gradlew test
🐳 Docker Support
Build and run with Docker:

bash
# Build image
./gradlew buildImage

# Run container
./gradlew runDocker

# Or manually
docker build -t edulab-ai-server .
docker run -p 8080:8080 -e JWT_SECRET=your-secret -e MISTRAL_API_KEY=your-key edulab-ai-server
📱 Mobile Client
This server is designed to work with the EduLab AI Android Client:

[EduLab AI Android Repository](https://github.com/Svyat000/EduLabAI.git)

The Android client provides:

Native mobile experience for students and teachers

Real-time assignment management

Code editor with syntax highlighting

Submission tracking and grading view

🚀 Deployment
Production Deployment
Set strong JWT secret

Configure reverse proxy (Nginx)

Set up SSL/TLS certificates

Configure database backups

Set up monitoring and logging

Environment Variables for Production
bash
JWT_SECRET=your-production-secret-key-here
MISTRAL_API_KEY=your-mistral-production-key
DATABASE_URL=your-production-database-url
📊 Monitoring & Logging
Structured logging with Logback

Request/response logging

Error tracking and monitoring

Performance metrics

🤝 Contributing
Fork the repository

Create a feature branch: git checkout -b feature/amazing-feature

Commit changes: git commit -m 'Add amazing feature'

Push to branch: git push origin feature/amazing-feature

Open a Pull Request

📄 License
This project is licensed under the MIT License - see the LICENSE file for details.

📞 Support
For support and questions:

Create an issue in the GitHub repository

Contact the development team

Check the API documentation

🔗 Links
[Ktor Documentation](https://ktor.io/docs/welcome.html)

[Mistral AI API Documentation](https://docs.mistral.ai/)

[Exposed ORM Documentation](https://github.com/JetBrains/Exposed)

Note: This server requires the EduLab AI Android client for full functionality. Make sure to set up both components for a complete educational platform experience.
