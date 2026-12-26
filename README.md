# NYC Food Finder 2.0

**An AI-powered, location-aware full-stack web application for exploring food assistance resources across New York City's five boroughs.**

NYC Food Finder combines a searchable MySQL resource directory, location-based search, an interactive map, and a multilingual AI assistant powered by the Anthropic Claude API. The goal is to make community information easier to discover and understand.

**Live Demo:** [NYC Food Finder on Railway](https://nyc-food-finder-production.up.railway.app/)

> **Project status:** Deployed on Railway with a cloud-hosted MySQL database. The directory contains 10 real food assistance organizations across all five boroughs, with names, addresses and ZIP codes checked against public sources and coordinates calibrated using NYC GeoSearch. This is a limited, manually maintained directory, not a real-time availability service. Please confirm service availability, hours and eligibility with the organization before visiting.

## Why I Built This

I wanted to explore how software engineering and AI could make essential community services more accessible. Food assistance can be difficult to navigate, especially when information is scattered or language is a barrier. This project is a practical exercise in connecting structured data, geographic search, and natural-language interaction to a community-focused use case.

## Key Features

### Resource Discovery

- Browse food resource listings across Manhattan, Brooklyn, Queens, the Bronx, and Staten Island.
- Filter results by borough without reloading the page.
- Display organization names and addresses in reusable, responsive result cards.
- Show a message when a search returns no matching resources.

### Nearby Search and Interactive Map

- Request the user's location through the browser's Geolocation API (with permission).
- Search within a selected radius of **1, 3, 5, or 10 miles**.
- Calculate geographic distances using the **Haversine formula** and sort nearby results by distance.
- Display the current search center, radius, and matching resource markers on an interactive **Leaflet / OpenStreetMap** map.
- Open marker popups showing resource names and addresses.
- Handle denied or unavailable location access with a helpful message.

### Multilingual AI Assistance

- Ask natural-language questions in English or other languages, including Chinese.
- Send relevant stored resource information to the **Anthropic Claude API** as part of the system context.
- Apply prompt instructions to avoid inventing organizations, addresses, or opening hours and to stay within the food-assistance domain.
- Render Markdown-formatted AI answers using **Marked** and sanitize the generated HTML using **DOMPurify**.
- Show loading and error messages, and prevent duplicate button submissions.
- Validate questions on the frontend and backend, including a **500 Java string-unit input limit** and a **512-output-token limit** for Claude requests.

### Server-Side Rate Limiting

- Apply fixed-window limits to the AI endpoint: **5 requests per client IP per 60 seconds**, **30 requests globally per 60 seconds**, and **300 requests globally per 24-hour window**.
- Return HTTP `429 Too Many Requests` when a limit is reached.
- Use synchronized updates, a `ConcurrentHashMap`, and scheduled cleanup of expired records; cap tracked IPs at 10,000.
- Use the Railway reverse proxy's `X-Real-IP` header, with a remote-address fallback. Forwarded headers must be trusted only within the intended proxy deployment.
- Keep counters in application memory; these safeguards limit admitted requests, not actual billing, and reset on process restart.

### Responsive UI

- Adapt input fields, buttons, maps, and resource cards for smaller screens using CSS media queries.
- Support desktop and mobile browser layouts.


## Application Screenshots

### AI Food Assistance — English

![English AI Query](screenshots/ai-query-english.png)

### Multilingual AI Assistance — Chinese

![Chinese AI Query](screenshots/ai-query-chinese.png)

### Browse All Boroughs

![All Boroughs](screenshots/all-boroughs.png)

### Filter by Borough — Manhattan

![Manhattan Filter](screenshots/manhattan-filter.png)

### Nearby Search and Interactive Map

Location-based resource discovery using the Haversine formula and Leaflet interactive maps.

![Nearby Search](screenshots/nearby-search.png)

### Mobile Responsive Design

A responsive interface designed for desktop and mobile browsers.

![Mobile View](screenshots/mobile-view.png)


## Tech Stack

| Layer | Technologies |
| --- | --- |
| Frontend | HTML5, CSS3, JavaScript, Fetch API, Browser Geolocation API |
| Maps | Leaflet 1.9.4, OpenStreetMap |
| Backend | Java 21, Spring Boot 4.0.9, Spring Web MVC, Spring Data JPA |
| Database | MySQL 8.4 |
| AI | Anthropic Claude API, Anthropic Java SDK 3.13.0, Claude Haiku 5.5 |
| AI response rendering | Marked, DOMPurify |
| Testing | JUnit 5, Mockito, Maven, curl |
| Deployment | Railway (Spring Boot application and MySQL service) |
| Build and development | Maven Wrapper, IntelliJ IDEA, MySQL Workbench, Git, GitHub |

## Architecture

The application separates HTTP request handling, business logic, persistence, and external AI integration.

```text
Browser (HTML / CSS / JavaScript, Geolocation, Leaflet)
                 |
             Fetch API
                 |
     +-----------+-----------+
     |                       |
FoodResourceController   ClaudeController
     |                       |
     |                       +---> RateLimitService (request check)
     |                       |
     |                  ClaudeService ----> Anthropic Claude API
     |                       |
     +----------+------------+
                |
       FoodResourceService
                |
          JPA Repository
                |
              MySQL
```

- **Controllers:** Expose HTTP endpoints and validate incoming requests.
- **FoodResourceService:** Retrieves resources, filters nearby matches by distance, and orders results.
- **DistanceCalculator:** Computes geographic distance using the Haversine formula.
- **RateLimitService:** Checks per-IP and global request budgets before calling the AI service.
- **ClaudeService:** Assembles resource context, sends requests to Claude, and handles AI service errors.
- **Repository / model:** Manage database access and food resource records through JPA.

### Nearby Search Workflow

1. The user chooses a radius and allows access to their browser location.
2. JavaScript calls the nearby-resource REST endpoint with latitude, longitude, and radius.
3. The backend calculates distances, selects matching records, and sorts results.
4. The frontend updates the resource cards and map markers.

### AI Request Workflow

1. The user submits a natural-language question.
2. `POST /api/ask` validates the question and checks server-side request limits.
3. `ClaudeService` loads resource context from the database and constructs the system prompt.
4. The backend calls Claude and returns a **plain-text Markdown** response.
5. The frontend converts the Markdown to HTML, sanitizes it with DOMPurify, and displays the result.

## REST API

| Method | Endpoint | Purpose |
| --- | --- | --- |
| `GET` | `/resources` | List all food resources |
| `GET` | `/resources?borough=Manhattan` | Filter by borough |
| `GET` | `/resources/nearby?latitude=40.75&longitude=-73.99&radius=3` | Find nearby resources (radius in miles) |
| `POST` | `/api/ask` | Ask the AI assistant a food-assistance question |

**Example AI request:**

```bash
curl -i -X POST http://localhost:8080/api/ask \
  -H 'Content-Type: application/json' \
  -d '{"question":"Where can I find free food in Queens?"}'
```

`POST /api/ask` returns a plain-text response.

| Status | Meaning |
| --- | --- |
| `200 OK` | Successful request |
| `400 Bad Request` | Missing, blank or overly long question |
| `429 Too Many Requests` | Request limit exceeded |
| `503 Service Unavailable` | AI service temporarily unavailable |

## Resource Data and Verification

The directory includes 10 real food assistance locations across NYC's five boroughs. Each record stores the organization name, borough, street address, ZIP code, latitude and longitude (plus a database ID).

- Organization names, addresses and ZIP codes were reviewed against organization websites and the [NYC HRA active food provider directory](https://www.nyc.gov/assets/hra/downloads/pdf/services/efap/CFC_ACTIVE.pdf).
- Address coordinates were compared with [NYC GeoSearch](https://geosearch.planninglabs.nyc/docs/) and calibrated for the interactive map and distance-based search.
- The local and Railway databases were updated and the coordinates were synchronized in the initialization script.
- Data review and post-update regression testing: December 2026.
- Coordinates describe address locations, not necessarily the precise entrance for food distribution.

The directory does not currently include operating hours, phone numbers or eligibility rules. Visitors should contact organizations directly to confirm current service availability, hours and requirements. Directory records are not updated in real time.

## Run Locally

### Prerequisites

- Java 21
- MySQL 8.4 or a compatible MySQL version
- An Anthropic API key and internet connection for AI features
- Git (optional if downloading the project as a ZIP)

### 1. Clone the repository

```bash
git clone https://github.com/candyhu-nyc/nyc-food-finder.git
cd nyc-food-finder
```

### 2. Initialize a fresh database

The tracked `sql/init.sql` contains the full seven-column table schema and ten food resource records. Run it **only against a fresh database**; its insert statements are not designed to be re-run on an existing populated table.

```bash
mysql -u root -p < sql/init.sql
```

The SQL script creates the `community_food_finder` database if necessary, creates the `food_resources` table if absent, and inserts the initial directory records. It is not a migration tool.

### 3. Configure credentials

The application uses environment variables instead of hardcoded secrets.

| Variable | Purpose |
| --- | --- |
| `DB_URL` | JDBC connection URL (default: `jdbc:mysql://localhost:3306/community_food_finder`) |
| `DB_USERNAME` | MySQL username (default: `root`) |
| `DB_PASSWORD` | Password for the configured MySQL account |
| `ANTHROPIC_API_KEY` | Anthropic API key used by the backend |
| `PORT` | HTTP server port (default: `8080`) |

Set these variables in your IDE's run configuration or shell session. The current development configuration assumes MySQL at `localhost:3306`, the `community_food_finder` database, and the local `root` account. Use environment variable overrides to configure your environment; the defaults are defined in `src/main/resources/application.properties`. A dedicated, least-privilege database account is recommended for deployment.

**Never commit real credentials, `.env` files, or IDE run configurations containing secrets.**

### 4. Build and run

On macOS or Linux:

```bash
./mvnw clean package
./mvnw spring-boot:run
```

Open **http://localhost:8080** in your browser.

## Cloud Deployment

The Spring Boot application and MySQL database run on Railway. The application reads connection credentials, the Anthropic API key and the assigned HTTP port through environment variables.

- Live application: [NYC Food Finder](https://nyc-food-finder-production.up.railway.app/)
- Source code: [GitHub repository](https://github.com/candyhu-nyc/nyc-food-finder)

The public demo relies on hosting and API availability. AI requests may be temporarily limited or unavailable; the resource directory is independent of the AI endpoint.

## Testing

Development included manual functional and regression testing of borough filters, nearby searches at several radii, map markers, denied geolocation permission, multilingual AI responses, and mobile layouts.

Backend validation was also tested directly with `curl`:

| Scenario | Observed result |
| --- | --- |
| Blank AI question | `HTTP 400` |
| AI question longer than 500 Java string units | `HTTP 400` |
| Valid Queens resource question | `HTTP 200` and relevant database-grounded response |

### Automated Unit Tests

The `RateLimitServiceTest` suite contains **10 JUnit tests**, all reported passing during local development. Mockito is used to control time without waiting for real windows to expire.

| Test scenario | Result |
| --- | --- |
| First request allowed | Passed |
| Sixth request from the same IP blocked | Passed |
| Independent limits for different IPs | Passed |
| 60-second window expiry and reset | Passed |
| Global request limit | Passed |
| 24-hour request limit | Passed |
| 24-hour window expiry and reset | Passed |
| Maximum tracked-IP capacity | Passed |
| Cleanup of expired records | Passed |
| Concurrent requests respect the per-IP limit | Passed |

Run the isolated rate-limiting suite:

```bash
./mvnw -Dtest=RateLimitServiceTest test
```

### Cloud and Regression Testing

- Tested the deployed AI endpoint: five permitted requests from the same IP followed by HTTP 429, with access restored after the time window expired.
- Tested a forged forwarded-header scenario; the tested requests remained subject to the per-IP limit. This is not a comprehensive proxy-security assessment.
- After coordinate calibration, confirmed that all 10 resources load, map markers and popups display, borough filtering works, nearby search and distance sorting work, and the AI assistant returns relevant resource information.

The application also includes a Spring Boot context-loading test. Standalone distance-calculation checks were performed manually; comprehensive automated coverage of geospatial search and API integration remains future work.

## Responsible AI, Security, and Limitations

- The AI assistant uses a small, manually maintained set of resource records; answers may be incorrect or incomplete.
- The directory contains **10 real food assistance locations covering all five boroughs**. Address information was reviewed against public sources, but records are not continuously re-verified.
- Opening hours, phone numbers, and eligibility requirements are not currently provided. Users should contact organizations before visiting.
- The system prompt provides behavioral guidance, but it cannot guarantee factual correctness or prevent all prompt-injection attempts.
- The backend enforces question-length validation; the frontend sanitizes rendered AI Markdown using DOMPurify.
- API credentials are held in environment variables. Dependencies should be reviewed and updated as needed.
- Server-side request throttling and output-token limits help reduce abuse and API usage. Authentication, persistent/distributed limits, comprehensive monitoring and guaranteed spending controls are not implemented.
- Automated test coverage, security review, and deployment monitoring are not yet comprehensive.
- The application is a publicly deployed MVP for community-resource discovery and demonstration, not a comprehensive or real-time emergency-services directory.

## Future Improvements

- Expand the directory to include more food assistance organizations across all five boroughs.
- Add opening hours, contact details and eligibility information, and establish a regular data-verification process.
- Improve deployment monitoring, persistent/distributed rate limiting, and API cost controls.
- Add search by ZIP code and organization name.
- Improve map behavior, accessibility, and geolocation error-state clarity.
- Expand JUnit coverage and add isolated integration tests for resource filtering, distance calculations and REST API behavior.
- Consider database-backed geospatial search when the dataset grows.

## AI-Assisted Development

This project was built through an AI-assisted development workflow. AI tools supported architecture discussions, coding guidance, debugging, documentation, and prompt engineering. My work included defining the problem and requirements, configuring the Java/MySQL environment, implementing and integrating features with guidance, testing functionality, troubleshooting errors, and reviewing AI-generated output.

The project helped me practice Java backend development, REST API design, database integration, geographic algorithms, concurrent request handling, automated testing, cloud deployment, and responsible AI development.

## Project Evolution

| Version | Scope |
| --- | --- |
| **1.0** | MySQL-backed food resource browsing, REST API, borough filtering, initial AI integration |
| **2.0** | GPS-based nearby search, Haversine distance sorting, interactive Leaflet map, responsive resource cards, Markdown-rendered AI replies, server-side rate limiting, JUnit tests, data verification and Railway cloud deployment |

---

*This project is a learning and portfolio application. It is not affiliated with the listed food assistance organizations.*

