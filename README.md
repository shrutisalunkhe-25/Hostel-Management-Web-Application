# Hostel Management System

A web-based Hostel Management System developed using Java Servlets, JDBC, PostgreSQL, HTML and CSS.

The application helps hostel administrators manage student records, room information and payment details through a simple web interface.

## Features

- **Admin Login:** Secure administrator authentication.
- **Student Management:** Add, view, edit and delete student records.
- **Room Management:** Manage hostel rooms, capacity and fees.
- **Payment Management:** Record, view, update and delete payment details.
- **Authentication Filter:** Protect application pages from unauthorized access.
- **Database Connectivity:** Connect Java Servlets with PostgreSQL using JDBC.

## Technologies Used

| Technology | Purpose |
|---|---|
| Java | Backend programming |
| Java Servlets | Server-side processing |
| JDBC | Database connectivity |
| PostgreSQL | Database |
| HTML & CSS | User interface |
| Apache Tomcat 10 | Servlet container |
| Maven | Project management and build |

## Project Structure

hostel-management-app/
├── src/
│   ├── main/
│   │   ├── java/com/hostel/
│   │   │   ├── config/
│   │   │   ├── filter/
│   │   │   └── servlet/
│   │   └── webapp/
│   │       ├── WEB-INF/
│   │       ├── dashboard.html
│   │       ├── index.html
│   │       ├── add-student.html
│   │       ├── add-room.html
│   │       └── add-payment.html
│   └── test/
├── pom.xml
└── .gitignore

## Database Configuration

The application uses PostgreSQL.

Configure these environment variables before running the application:

- `DB_URL` – PostgreSQL JDBC connection URL.
- `DB_USER` – PostgreSQL username.
- `DB_PASSWORD` – PostgreSQL password.

Never upload actual database credentials to GitHub.

## Running the Project Locally

1. Install JDK, Maven, PostgreSQL and Apache Tomcat.
2. Create and configure the `hostel_management` database.
3. Configure the database environment variables.
4. Build the Maven project to generate the WAR file.
5. Deploy the WAR file to Apache Tomcat.
6. Start Tomcat and open the application in your browser.

## Application Modules

1. Admin Authentication
2. Student Management
3. Room Management
4. Payment Management

## Developer

**Shruti Salunkhe**

- GitHub: [shrutisalunkhe-25](https://github.com/shrutisalunkhe-25)

---

*This project was developed as an academic project to learn Java web development, Servlets, JDBC and database management.*