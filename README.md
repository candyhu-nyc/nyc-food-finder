# NYC Food Finder

## Project Overview

NYC Food Finder is a full-stack web application designed to help people find free food assistance resources across New York City's five boroughs.

The application allows users to browse food assistance organizations and filter resources by borough through a simple and user-friendly interface.

## Motivation

This project was inspired by my interest in using technology to make essential community services more accessible. My goal is to help people find food assistance information more easily.
## Features

- Browse food assistance resources across New York City's five boroughs.
- Filter food resources by borough.
- Retrieve resource data from a MySQL database through a REST API.
- Display search results dynamically without reloading the page.
- Display a helpful message when no resources are found.
- Simple and user-friendly web interface.

## Application Screenshots

### All Boroughs

Display all food assistance resources across New York City's five boroughs.

![All Boroughs](screenshots/all-boroughs.png)

### Filter by Borough - Manhattan

Dynamically filter food assistance resources by the selected borough.

![Manhattan Filter](screenshots/manhattan-filter.png)

## Tech Stack

### Frontend
- HTML5
- CSS3
- JavaScript (Fetch API)

### Backend
- Java 21
- Spring Boot 4.0.9
- Spring Web MVC
- Spring Data JPA
- REST API

### Database
- MySQL 8.4

### Development Tools
- IntelliJ IDEA
- Maven
- MySQL Workbench
- Git

## System Architecture

The application follows a layered architecture that separates the presentation, business logic, and data access layers.

```text
Frontend (HTML / CSS / JavaScript)
              |
              v
REST Controller
              |
              v
Service Layer
              |
              v
Repository Layer
              |
              v
MySQL Database
```

- Controller: Handles HTTP requests and returns JSON responses.
- Service: Handles business logic and resource filtering.
- Repository: Retrieves data from the MySQL database using Spring Data JPA.
- Model: Represents food resource entities.

## API Endpoints

| HTTP Method | Endpoint | Description |
|-------------|----------|-------------|
| GET | /resources | Retrieve all food resources |
| GET | /resources?borough=Manhattan | Retrieve resources by borough |

### Example Request

```http
GET http://localhost:8080/resources?borough=Manhattan
```

### Example Response

```json
[
    {
        "id": 1,
        "name": "Food Bank For NYC Community Kitchen",
        "borough": "Manhattan"
    }
]
```

The response is an illustrative example. Actual IDs and resource records may vary.
## Getting Started

### Prerequisites

- Java 21
- MySQL 8.4
- Git
- IntelliJ IDEA (optional)

### 1. Set Up the Database

Create a MySQL database and a table for food resources.

```sql
CREATE DATABASE community_food_finder;

USE community_food_finder;

CREATE TABLE food_resources (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    borough VARCHAR(50) NOT NULL
);
```

### 2. Insert Sample Data

```sql
INSERT INTO food_resources (name, borough)
VALUES
    ('New York Common Pantry', 'Manhattan'),
    ('CHiPS', 'Brooklyn'),
    ('Part of the Solution', 'Bronx'),
    ('The River Fund New York', 'Queens'),
    ('Project Hospitality', 'Staten Island');
```

### 3. Configure the Database Connection

Update the database username and URL in
`src/main/resources/application.properties` if needed.

Set the `DB_PASSWORD` environment variable with your own
MySQL password.

### 4. Run the Application

On macOS or Linux:

```bash
./mvnw spring-boot:run
```

### 5. Open the Application

Visit http://localhost:8080 in your web browser.

## Known Limitations

- The current version is an MVP intended for demonstration
  and learning purposes.
- The database contains a limited set of food assistance
  organizations.
- Resource information is not updated in real time.
- Addresses, opening hours, and contact information are
  not yet available.
- A known security vulnerability remains in the transitive
  android-json test dependency (CVE-2026-110974).
  This dependency is limited to the test scope and will
  be addressed in a future release.
## Future Improvements

- Expand the food resource database across all five boroughs.
- Add addresses, opening hours, and contact information.
- Integrate an interactive map for location-based searches.
- Add search functionality by ZIP code and organization name.
- Improve mobile responsiveness and accessibility.
- Implement error handling and automated testing.
- Explore AI-powered assistance to help users find
  relevant food resources more easily.
- Deploy the application to a cloud platform.