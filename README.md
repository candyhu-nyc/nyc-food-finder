# NYC Food Finder 2.0

**An AI-powered, location-aware full-stack web application for exploring food assistance resources across New York City's five boroughs.**

NYC Food Finder combines a searchable MySQL resource directory, location-based search, an interactive map, and a multilingual AI assistant powered by the Anthropic Claude API. The goal is to make community information easier to discover and understand.

> **Project status:** The application has been built and tested locally. Public cloud deployment is in progress; a live demo URL is not yet available. Resource listings are sample project data and are **not** a verified, real-time directory. Contact organizations to confirm eligibility, hours, and service availability.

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
- Validate questions on the frontend and backend, including a **500-character input limit** and a **512-output-token limit** for Claude requests.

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
| Build and development | Maven Wrapper, IntelliJ IDEA, MySQL Workbench, Git, GitHub, curl |

## Architecture

The application separates HTTP request handling, business logic, persistence, and external AI integration.

```text
Browser (HTML / CSS / JavaScript)
    |  Fetch API           |  Geolocation + Leaflet
    v                      v
Spring Boot REST Controllers
    |                         |
    v                         v
FoodResourceService        ClaudeService
    |                         |      |
    |                         |      +--> Anthropic Claude API
    |                         |
    +----> JPA Repository <---+
                 |
                 v
             MySQL
```

- **Controllers:** Expose HTTP endpoints and validate incoming requests.
- **FoodResourceService:** Retrieves resources, filters nearby matches by distance, and orders results.
- **DistanceCalculator:** Computes geographic distance using the Haversine formula.
- **ClaudeService:** Assembles resource context, sends requests to Claude, and handles AI service errors.
- **Repository / model:** Manage database access and food resource records through JPA.

### Nearby Search Workflow

1. The user chooses a radius and allows access to their browser location.
2. JavaScript calls the nearby-resource REST endpoint with latitude, longitude, and radius.
3. The backend calculates distances, selects matching records, and sorts results.
4. The frontend updates the resource cards and map markers.

### AI Request Workflow

1. The user submits a natural-language question.
2. `POST /api/ask` receives and validates the question.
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

`POST /api/ask` returns a plain-text response. Valid requests return `200 OK`; blank or overly long questions return `400 Bad Request`; supported AI service failure handling returns `503 Service Unavailable`.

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

The tracked `sql/init.sql` contains the full seven-column table schema and ten starter food resource records. Run it **only against a fresh database**; its insert statements are not designed to be re-run on an existing populated table.

```bash
mysql -u root -p < sql/init.sql
```

The SQL script creates the `community_food_finder` database if necessary, creates the `food_resources` table if absent, and inserts the starter records. It is not a migration tool.

### 3. Configure credentials

The application uses environment variables instead of hardcoded secrets.

| Variable | Purpose |
| --- | --- |
| `DB_PASSWORD` | Password for the configured MySQL account |
| `ANTHROPIC_API_KEY` | Anthropic API key used by the backend |

Set these variables in your IDE's run configuration or shell session. The current development configuration assumes MySQL at `localhost:3306`, the `community_food_finder` database, and the local `root` account. Adjust `src/main/resources/application.properties` for your environment. A dedicated, least-privilege database account is recommended for deployment.

**Never commit real credentials, `.env` files, or IDE run configurations containing secrets.**

### 4. Build and run

On macOS or Linux:

```bash
./mvnw clean package
./mvnw spring-boot:run
```

Open **http://localhost:8080** in your browser.

## Testing

Development included manual functional and regression testing of borough filters, nearby searches at several radii, map markers, denied geolocation permission, multilingual AI responses, and mobile layouts.

Backend validation was also tested directly with `curl`:

| Scenario | Observed result |
| --- | --- |
| Blank AI question | `HTTP 400` |
| AI question longer than 500 Java string units | `HTTP 400` |
| Valid Queens resource question | `HTTP 200` and relevant database-grounded response |

A local Maven package build completed successfully. The Maven test run reported **1 test executed, 0 failures, 0 errors**. This is limited automated coverage, not proof of complete production readiness. The standalone distance-calculation checks were run manually and are not yet JUnit tests.

## Responsible AI, Security, and Limitations

- The AI assistant uses a small, manually maintained set of resource records; answers may be incorrect or incomplete.
- The current database contains **10 example listings covering all five boroughs**. Records, addresses, geographic coordinates, eligibility, and services are not continuously verified or updated.
- Opening hours, phone numbers, and eligibility requirements are not currently provided. Users should contact organizations before visiting.
- The system prompt provides behavioral guidance, but it cannot guarantee factual correctness or prevent all prompt-injection attempts.
- The backend enforces question-length validation; the frontend sanitizes rendered AI Markdown using DOMPurify.
- API credentials are held in environment variables. Dependencies should be reviewed and updated as needed.
- **Authentication and server-side request rate limiting are not implemented.** The AI endpoint must have appropriate abuse and spending protections before unrestricted public deployment.
- Automated test coverage, security review, and deployment monitoring are not yet comprehensive.
- The application is currently a **local MVP**, not a verified public emergency-services directory.

## Future Improvements

- Deploy the application to a cloud platform and verify the live environment.
- Implement server-side rate limiting, monitoring, and API cost controls.
- Expand and verify food resource coverage; add opening hours, contact details, and eligibility information.
- Add search by ZIP code and organization name.
- Improve map behavior, accessibility, and geolocation error-state clarity.
- Add JUnit unit tests and isolated integration tests for resource filtering and distance calculations.
- Consider database-backed geospatial search when the dataset grows.

## AI-Assisted Development

This project was built through an AI-assisted development workflow. AI tools supported architecture discussions, coding guidance, debugging, documentation, and prompt engineering. My work included defining the problem and requirements, configuring the Java/MySQL environment, implementing and integrating features with guidance, testing functionality, troubleshooting errors, and reviewing AI-generated output.

The project helped me practice Java backend development, REST API design, database integration, geographic algorithms, and the responsible use of generative AI.

## Project Evolution

| Version | Scope |
| --- | --- |
| **1.0** | MySQL-backed food resource browsing, REST API, borough filtering, initial AI integration |
| **2.0 (local)** | GPS-based nearby search, Haversine distance sorting, interactive Leaflet map, responsive resource cards, Markdown-rendered AI replies, extended validation and testing |

---

*This project is a learning and portfolio application. It is not affiliated with the listed food assistance organizations.*
