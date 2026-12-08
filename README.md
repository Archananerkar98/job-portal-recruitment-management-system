# Job Portal & Recruitment Management System

## Project Overview
A full-stack web application that connects job seekers with recruiters and companies. Job seekers can search and apply for jobs, while recruiters can manage job postings and applications. Admins can manage users, companies, jobs, and recruitment activities.

## Technologies Used

**Backend**
- Java 21
- Spring Boot
- Spring Security
- JWT Authentication
- Hibernate / JPA
- REST APIs

**Frontend**
- React.js
- JavaScript
- HTML5
- CSS3
- Bootstrap

**Database**
- PostgreSQL

**Tools**
- Eclipse IDE
- Visual Studio Code
- Postman
- Git & GitHub

## Main Features

### Job Seeker
- User registration and login
- Search and browse jobs
- Apply for jobs
- Upload and download resumes
- Track application status
- Manage interviews
- Receive notifications

### Recruiter
- Recruiter dashboard
- Create, update, and delete job postings
- Manage job applications
- Shortlist, reject, and select candidates
- Schedule and manage interviews

### Admin
- Admin dashboard
- Manage users and companies
- Manage job postings
- Approve or reject job postings
- Manage job categories
- View application reports and analytics

## Security
- JWT-based authentication
- Role-based authorization
- Password encryption using BCrypt
- Protected frontend routes
- Backend endpoint security

## Database
PostgreSQL is used to store user, company, job, application, interview, notification, and related information.

## How to Run the Project

### Backend
1. Open the backend project in Eclipse.
2. Configure PostgreSQL database settings in `application.properties`.
3. Run the Spring Boot application.
4. Backend runs at `http://localhost:8080`.

### Frontend
1. Open the frontend folder in VS Code.
2. Install dependencies:
   `npm install`
3. Start the frontend:
   `npm run dev`
4. Open `http://localhost:5173`.

## Author
Java Full Stack Developer
