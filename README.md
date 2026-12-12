# HelpDesk & Ticketing System Portal

## Project Overview
The HelpDesk & Ticketing System Portal is a web-based application developed to simplify and manage IT support requests within an organization. It allows employees to report technical issues by creating support tickets and enables the IT support team to track, manage, and resolve them efficiently.

## Objectives
- Simplify the process of reporting IT-related issues.
- Manage and track employee support tickets.
- Improve communication between employees and IT support staff.
- Monitor ticket status and resolution progress.
- Provide an organized platform for IT support management.

## Key Features
- Employee login and authentication.
- Employee dashboard.
- Create and submit support tickets.
- View and track ticket status.
- IT support dashboard.
- Manage and update support tickets.
- Ticket activity tracking.
- Notifications for ticket updates.

## Technology Stack
- **Backend:** Java, Spring Boot
- **Frontend:** HTML, CSS, Thymeleaf
- **Database:** MySQL
- **ORM:** Spring Data JPA
- **Security:** Spring Security
- **Build Tool:** Maven

## Project Structure
```text
empsystem/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/emp/empsystem/
│   │   │       ├── config/
│   │   │       ├── controller/
│   │   │       ├── entity/
│   │   │       ├── repository/
│   │   │       └── service/
│   │   └── resources/
│   │       ├── static/
│   │       ├── templates/
│   │       └── application.properties
├── pom.xml
└── README.md
```

## How to Run the Project

1. Clone the repository.
2. Open the project in Spring Tool Suite or VS Code.
3. Configure the database connection in `application.properties`.
4. Create the required MySQL database.
5. Install the Maven dependencies.
6. Run `EmpsystemApplication.java`.
7. Open your browser and visit:

```text
http://localhost:8080
```

## Future Enhancements
- Employee feedback and rating system.
- Advanced ticket analytics and graphical reports.
- Email notifications.
- Improved reporting and performance monitoring.

## Author
**Shaik Mohammad Tahir**

B.Tech – Computer Science and Engineering (AI & ML)

## Repository
[HelpDesk-Portal](https://github.com/TAHIR-9177/HelpDesk-Portal)
