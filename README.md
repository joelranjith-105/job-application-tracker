# Internship & Job Application Tracker

A full-stack Java web application built with **Spring Boot, Spring Security, Spring Data JPA, Thymeleaf, Bootstrap 5, and MySQL** that helps students and job seekers manage internship and job applications, track multi-round interviews, and stay on top of recruiter follow-ups.

## Features

- **User Authentication & Data Isolation:** Secure registration and login using Spring Security and BCrypt password hashing; each user accesses only their own records.
- **Interactive Dashboard:** Live status summary cards tracking *Total, Applied, Under Review, Interview, Offer,* and *Rejected* applications.
- **Smart Follow-up & Deadline Reminders:** Schedule follow-up reminders tied to specific applications with automatic *Overdue*, *Due Today*, *Upcoming*, and *Completed* status badges and one-click completion toggle.
- **Interview Round Tracking:** Log individual interview stages (*Online Assessment, Technical, HR*) per application, including mode, date, meeting links, questions asked, and notes.
- **Search, Filter & CSV Export:** Filter applications by keyword (company, role, location), status, or type (*Internship / Full-Time*), and export all records to CSV in one click.
- **Server-Side Validation:** Form input validation using Jakarta Bean Validation with clear inline error feedback.

## Screenshots

### Dashboard & Smart Reminders
![Dashboard](screenshots/dashboard.png)

### Add / Edit Application
![Add Application](screenshots/add-application.png)

### Interview Rounds Tracking
![Interview Rounds](screenshots/interview-rounds.png)

### User Login
![Login](screenshots/login.png)

## Tech Stack

| Layer | Technology |
|---|---|
| **Backend** | Java, Spring Boot, Spring MVC, Spring Data JPA (Hibernate), Spring Security |
| **Frontend** | Thymeleaf, HTML5, CSS3, Bootstrap 5, Bootstrap Icons |
| **Database** | MySQL 8 |
| **Build Tool** | Maven |

## Database Schema

The application uses four relational tables in MySQL (`job_tracker_db`):

- `users` — Stores user profile details and BCrypt-hashed passwords.
- `job_applications` — Stores application records linked to `users` (`user_id` FK).
- `reminders` — Stores follow-up dates, notes, and completion state linked to `job_applications` (`application_id` FK).
- `interview_rounds` — Stores round details, status, meeting links, and questions asked linked to `job_applications` (`application_id` FK).

## Architecture

Follows a standard layered MVC architecture:

`Browser (Thymeleaf + Bootstrap) -> Controller -> Service -> Repository (Spring Data JPA) -> MySQL`

## Getting Started

### Prerequisites
- Java JDK 17+ (tested on JDK 25)
- MySQL Server 8.x

### Setup & Run
1. Clone the repository:
   ```bash
   git clone [https://github.com/joelranjith-105/job-application-tracker.git](https://github.com/joelranjith-105/job-application-tracker.git)
   cd job-application-tracker
   ```
2. Create the MySQL database:
   ```sql
   CREATE DATABASE job_tracker_db;
   ```
3. Configure your MySQL credentials in `src/main/resources/application.properties`:
   ```properties
   spring.datasource.username=root
   spring.datasource.password=YOUR_MYSQL_PASSWORD
   ```
4. Run the application using the Maven wrapper:
   ```bash
   # macOS / Linux
   ./mvnw spring-boot:run

   # Windows PowerShell
   .\mvnw.cmd spring-boot:run
   ```
5. Open `http://localhost:8080`, register an account, and start tracking applications.
