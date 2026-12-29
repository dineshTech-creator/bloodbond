# BloodBond — Spring Boot Edition

Smart Blood Donation Management System, converted from the original
Servlet/JSP + JDBC project to **Spring Boot + Spring MVC + Spring Data JPA + Thymeleaf + MySQL 5.0**.

## Stack

| Layer      | Technology                              |
|------------|-----------------------------------------|
| Runtime    | Java 8, Spring Boot 2.7.18              |
| Web        | Spring MVC (controllers + Thymeleaf)    |
| Persistence| Spring Data JPA / Hibernate 5.6         |
| Database   | MySQL 5.0 (Connector/J 5.1.49)          |
| Email      | Spring Boot Mail (JavaMailSender)       |

## Setup

1. **Create the database.** Either import the script, or let Hibernate create the
   tables on first start (the schema itself must exist):

   ```bash
   mysql -uroot -proot < database/bloodbond.sql
   ```

   If you prefer Hibernate to build the tables:
   ```sql
   CREATE DATABASE IF NOT EXISTS bloodbond DEFAULT CHARACTER SET utf8;
   ```

2. **Check the credentials** in `src/main/resources/application.properties`
   (defaults: `root` / `root` on `localhost:3306/bloodbond`).

3. **Run**

   ```bash
   mvn spring-boot:run
   ```

   Open <http://localhost:8080>.

## Logins

| Role     | URL               | Credentials                                  |
|----------|-------------------|----------------------------------------------|
| Donor    | `/donor/login`    | registered donor email + password            |
| Receiver | `/receiver/login` | registered receiver email + password         |
| Admin    | `/admin/login`    | `admin` / `admin` (see `bloodbond.admin.*`)   |

A hospital must exist before a receiver can register — add one from
**Admin → Add Hospital**.

## Email notifications

Approving a donor sends a mail to the receiver. Set the environment variables
`MAIL_USERNAME` (the Gmail address) and `MAIL_PASSWORD` (a Gmail app password)
before starting. If they are not set, the approval still succeeds and the mail
step is only logged.

## Request lifecycle

```
Receiver adds patient  ->  Receiver sends request (PENDING)
      -> Donor offers to donate (donor_response PENDING)
      -> Admin approves (request ADMIN_APPROVED, email sent, then EMAIL_SENT)
```

## Project layout

```
src/main/java/com/bloodbond
├── BloodBondApplication.java
├── config/        WebConfig, LoginInterceptor (session/role guards)
├── controller/    Home, Auth, Donor, Receiver, Admin
├── dto/           registration forms + listing projections
├── entity/        Hospital, Donor, Receiver, Patient, BloodRequest, DonorResponse
├── repository/    Spring Data JPA repositories
└── service/       DonorService, ReceiverService, AdminService, EmailService

src/main/resources
├── application.properties
├── static/css/style.css
└── templates/     Thymeleaf views (index, login, donor/, receiver/, admin/)
```
