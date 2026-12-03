# Smart Appointment

Smart Appointment is a backend application designed to simplify appointment management for barbershops and small businesses.

The project aims to provide a flexible appointment management system where businesses can manage their employees, working hours, breaks, and customer appointments through a centralized platform.

**Project Status:** 🚧 In Development

## Tech Stack

The project is being developed using the following technologies:

- **Java 21**
- **Spring Boot**
- **Spring Data JPA**
- **Spring Security**
- **Spring Web**
- **MySQL**
- **JWT (JSON Web Token)**
- **Redis** (Planned for refresh token management)
- **Docker & Docker Compose**
- **Maven**

## Current Features

The application is currently under active development. Implemented features include:

### Authentication & Authorization
- JWT-based authentication.
- Role-based authorization.
- Account-based access control.

### Working Hours Management
- Defining employee working hours.
- Managing working days.
- Configuring daily working hour intervals.

### Break Time Management
- Creating break time records for employees.
- Associating break times with employee working hours.
- Updating and deleting break time records.
- Employee-based authorization for break time operations.
- Validating break times against employee working hours.

## Project Structure

The application follows a layered architecture to maintain separation of concerns and improve maintainability.

The main layers include:

- **Controller:** Handles incoming HTTP requests and API responses.
- **Service:** Contains business logic and application rules.
- **Repository:** Handles database operations using Spring Data JPA.
- **Entity:** Represents database entities and relationships.
- **DTO:** Manages data transfer between API layers.
- **Mapper:** Handles entity and DTO conversions.
- **Config:** Contains application configurations, including Spring Security configuration.

## Getting Started

### Prerequisites

Make sure you have the following installed:

- Java 17 or later
- Maven
- Docker
- Docker Compose

### Installation

1. Clone the repository:

   ```bash
   git clone <repository-url>
   ```

2. Navigate to the project directory:

   ```bash
   cd smart-appointment
   ```

3. Configure the required environment variables:

   ```env
   MYSQL_URL=jdbc:mysql://localhost:3306/appointment
   MYSQL_USERNAME=your_username
   MYSQL_PASSWORD=your_password
   JWT_SECRET=your_jwt_secret
   ```

4. Start the required services using Docker Compose:

   ```bash
   docker compose up -d
   ```

5. Run the application:

   ```bash
   ./mvnw spring-boot:run
   ```


## Project Goals

The main goals of this project are:

- Building a maintainable and scalable backend architecture.
- Applying Spring Boot and Spring Security best practices.
- Implementing secure authentication and authorization mechanisms.
- Managing complex business rules related to appointment scheduling.
- Improving code quality through testing and clean code principles.

---

**Note:** Smart Appointment is a personal development project and is currently under active development. Features and architecture may evolve as development progresses.
