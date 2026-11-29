
# NYC Food Finder 2.0

An AI-powered full-stack web application that helps people find free food assistance resources across New York City's five boroughs.

## Project Overview

NYC Food Finder combines a structured food resource database with an AI-powered assistant using the Anthropic Claude API.

Users can browse food assistance organizations, filter resources by borough, and ask questions in their preferred language through a simple web interface.

## Motivation

This project was inspired by my interest in using technology to make essential community services more accessible.

My goal is to explore how software engineering and AI can work together to help people access useful information, reduce language barriers, and make everyday services more accessible.

## Features

### Food Resource Finder

- Browse food assistance resources across New York City's five boroughs.
- Filter resources by borough.
- Retrieve resource data from a MySQL database through a REST API.
- Display search results dynamically without reloading the page.
- Display a helpful message when no resources are found.

### AI-Powered Food Assistance

- Integration with the Anthropic Claude API.
- Natural language food assistance queries.
- Multilingual support.
- Database-grounded AI responses.
- System prompts designed to reduce hallucinations.
- Restrictions on unrelated questions.
- Graceful error handling when the AI service is unavailable.
- Frontend and backend input validation.
- Loading indicators and duplicate-click prevention.


## Application Screenshots

### AI-Powered Food Assistance - English

Natural language food assistance queries powered by the Anthropic Claude API.

![English AI Query](screenshots/ai-query-english.png)

### Multilingual AI Assistance - Chinese

Chinese-language queries and responses help reduce language barriers when accessing community resources.

![Chinese AI Query](screenshots/ai-query-chinese.png)

### All Boroughs

Browse food assistance resources across New York City's five boroughs.

![All Boroughs](screenshots/all-boroughs.png)

### Filter by Borough - Manhattan

Dynamically filter food assistance resources by borough.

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
- Maven

### Database

- MySQL 8.4

### Artificial Intelligence

- Anthropic Claude API
- Claude Haiku 5.5
- Anthropic Java SDK 3.13.0
- Prompt Engineering
- Database Context Injection

### Development Tools

- IntelliJ IDEA
- MySQL Workbench
- Git
- GitHub
- curl

## System Architecture

The application follows a layered architecture that separates presentation, business logic, data access, and AI integration.

```text
Frontend (HTML / CSS / JavaScript)
              |
              v
       REST Controllers
          /        \
         v          v
FoodResourceService  ClaudeService
         ^          |
         |__________|
         |          |
         v          v
    Repository   Claude API
         |
         v
   MySQL Database
```

- Controller: Handles HTTP requests, input validation, and responses.
- FoodResourceService: Handles resource retrieval and filtering.
- ClaudeService: Retrieves database context, constructs prompts, calls the Claude API, and processes AI responses.
- Repository: Retrieves data from MySQL using Spring Data JPA.
- Model: Represents food resource entities.

## AI Request Workflow

1. The user submits a question through the web interface.
2. JavaScript sends an HTTP POST request to the backend.
3. ClaudeController validates the input.
4. ClaudeService retrieves food resource data from MySQL.
5. The resource data is combined with a structured system prompt.
6. Claude generates a response based on the supplied context.
7. The response is returned to the frontend and displayed to the user.

## API Endpoints

| HTTP Method | Endpoint | Description |
|-------------|----------|-------------|
| GET | /resources | Retrieve all food resources |
| GET | /resources?borough=Manhattan | Filter resources by borough |
| POST | /api/ask | Submit a natural language question |

### AI Request Example

```http
POST /api/ask
Content-Type: application/json
```

```json
{
    "question": "Where can I find free food in Queens?"
}
```

The AI endpoint returns a plain-text response.

### HTTP Status Codes

| Status Code | Description |
|-------------|-------------|
| 200 | Successful request |
| 400 | Missing, blank, or excessively long question |
| 503 | AI service unavailable |

## Responsible AI and Safety

The application incorporates basic safeguards to improve the reliability and responsible use of AI-generated information.

- Supply database records as context for AI responses.
- Instruct the model not to invent organizations, addresses, or opening hours.
- Restrict responses to food assistance-related questions.
- Acknowledge missing resource information.
- Encourage users to verify service availability before visiting.
- Validate user input on both the frontend and backend.
- Limit questions to 500 Java string-length units.
- Limit the maximum AI output to 512 tokens.
- Handle API failures without exposing internal error details.
- Store API keys and database passwords in environment variables.

These safeguards reduce risks but do not guarantee that every AI response is accurate or that all prompt injection attempts will be prevented.

## Testing

Manual functional, integration, and regression testing was performed during development.

| Test Scenario | Result |
|---------------|--------|
| English food assistance query | Passed |
| Chinese food assistance query | Passed |
| Out-of-area query | Tested |
| Unrelated question | Passed |
| Basic prompt injection attempt | Passed |
| Frontend empty input validation | Passed |
| Backend empty input validation | Passed |
| Missing question field | Passed |
| Question exceeding length limit | Passed |
| Valid API request - HTTP 200 | Passed |
| Invalid API key - HTTP 503 | Passed |
| Borough filtering regression test | Passed |
| Dependency upgrade regression test | Passed |

Security-related dependency warnings identified during development were reviewed, and Jackson and OpenTelemetry dependencies were upgraded.

These tests represent initial MVP validation rather than comprehensive security or production-readiness testing.

## Getting Started

### Prerequisites

- Java 21
- MySQL 8.4
- Git
- Anthropic API account and API key
- IntelliJ IDEA (optional)

### 1. Clone the Repository

```bash
git clone https://github.com/candyhu-nyc/nyc-food-finder.git
cd nyc-food-finder
```

### 2. Set Up the Database

```sql
CREATE DATABASE community_food_finder;

USE community_food_finder;

CREATE TABLE food_resources (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    borough VARCHAR(50) NOT NULL
);
```

### 3. Insert Sample Data

```sql
INSERT INTO food_resources (name, borough)
VALUES
    ('New York Common Pantry', 'Manhattan'),
    ('CHiPS', 'Brooklyn'),
    ('Part of the Solution', 'Bronx'),
    ('The River Fund New York', 'Queens'),
    ('Project Hospitality', 'Staten Island');
```

### 4. Configure Environment Variables

Set the following environment variables in your local development environment or IntelliJ IDEA run configuration.

| Variable | Description |
|----------|-------------|
| DB_PASSWORD | Your MySQL database password |
| ANTHROPIC_API_KEY | Your Anthropic API key |

Update the database URL and username in `src/main/resources/application.properties` if necessary.

Never commit actual API keys or database passwords to GitHub.

### 5. Run the Application

On macOS or Linux:

```bash
./mvnw spring-boot:run
```

### 6. Open the Application

Visit http://localhost:8080 in your web browser.


## AI-Assisted Development

This project was developed using an AI-assisted development workflow, combining human judgment with AI capabilities.

AI tools were used to support architecture design, code generation, debugging, prompt engineering, and security review.

My contributions included defining project requirements, setting up the development environment, implementing and configuring features with AI assistance, conducting functional testing, and evaluating AI-generated responses.

Through this project, I gained practical experience in AI integration, prompt engineering, and responsible AI development.

## Known Limitations

- The application is a locally running MVP intended for demonstration and learning.
- The database contains a limited set of food assistance organizations.
- Resource information is not updated in real time.
- Addresses, opening hours, and contact information are not yet available.
- AI-generated responses may contain inaccuracies.
- API usage requires an internet connection and may incur costs.
- Authentication and API rate limiting have not yet been implemented.
- Automated test coverage and comprehensive security testing remain future work.
- The previously identified android-json test dependency vulnerability (CVE-2026-110974) has not yet been re-evaluated.

## Future Improvements

- Expand and regularly update the food resource database.
- Add addresses, opening hours, and contact information.
- Integrate an interactive map for location-based searches.
- Add ZIP code and organization name searches.
- Improve mobile responsiveness and accessibility.
- Improve AI response evaluation and reliability.
- Implement API rate limiting.
- Add automated unit and integration tests.
- Deploy the application to a cloud platform.

## Project Evolution

| Version | Features |
|---------|----------|
| 1.0 | Full-stack food resource browsing and borough filtering |
| 2.0 | Claude API integration, multilingual AI assistance, input validation, exception handling, and security improvements |
