# NYC Food Finder 2.0

**An AI-powered, location-aware full-stack web application for discovering food assistance resources across New York City's five boroughs.**

NYC Food Finder combines a MySQL resource directory, location-based search, an interactive map, and a multilingual AI assistant powered by the Anthropic Claude API. Its goal is to make community information easier to discover and understand.

**Live demo:** [NYC Food Finder on Railway](https://nyc-food-finder-production.up.railway.app/)

> **Release status:** Version 2.0 was deployed to Railway on December 26, 2026, with 527 official service records in the cloud database and 21 passing local automated tests. Post-deployment smoke checks passed for resource browsing, borough filtering, nearby search, and a Chinese AI query. The directory is not a real-time availability service. Confirm service schedules, availability, and eligibility before visiting.

## Why I Built This

I wanted to explore how software engineering and AI could make essential community services more accessible. Food assistance can be difficult to navigate when information is scattered or language is a barrier. This project connects structured public data, geographic search, and natural-language interaction to a practical community-focused use case.

## Key Features

### Resource Discovery

- Browse **527 official service records** across Manhattan, Brooklyn, Queens, the Bronx, and Staten Island.
- Filter results by borough without reloading the page.
- Display organization names, addresses, service types, published days and hours, and phone numbers in responsive cards. Missing phone numbers are labeled as unavailable.
- Distinguish food pantries (take-home groceries) from soup kitchens (prepared meals). An organization may have multiple service records at the same address.
- Show a helpful message when no matching resources are found.

### Nearby Search and Interactive Map

- Request browser geolocation with the user's permission.
- Search within a selected radius of **1, 3, 5, or 10 miles**.
- Compute straight-line geographic distance using the **Haversine formula**, calculate it once per resource, and sort matching results from nearest to farthest.
- Return a dedicated nearby-resource DTO with distance and service information.
- Display the search center, radius, and matching markers on an interactive **Leaflet / OpenStreetMap** map, with resource names and addresses in marker popups.
- Validate geographic coordinates and the radius on the backend; handle unavailable or denied geolocation on the frontend.

### Multilingual AI Assistance

- Ask natural-language questions in English, Chinese, or Spanish; basic queries in all three languages were tested locally.
- Recognize borough names using English and Chinese keywords; common Spanish borough names match the English keywords.
- Retrieve the identified borough's records before assembling Claude's context, rather than sending the entire directory. If no borough is identified, no resource records are retrieved and the assistant is instructed to request a borough when necessary.
- Supply organization name, borough, address, service type, days, hours, and phone number as structured text context.
- Instruct Claude to use provided records, acknowledge missing information, avoid claiming real-time availability, and offer NYC311 as an approved fallback.
- Render Markdown with **Marked** and sanitize generated HTML with **DOMPurify**.
- Display loading and error states and prevent duplicate button submissions.
- Validate questions on the frontend and backend (500 Java string units); cap API output at 2,048 tokens and request up to three concise recommendations by default.

### Server-Side Rate Limiting

- Apply fixed-window limits to the AI endpoint: **5 requests per client IP per 60 seconds**, **30 globally per 60 seconds**, and **300 globally per 24-hour window**.
- Return HTTP `429 Too Many Requests` when a limit is reached.
- Use synchronized updates, a `ConcurrentHashMap`, scheduled cleanup, and a 10,000 tracked-IP cap.
- The implementation uses the Railway proxy's `X-Real-IP` header with a remote-address fallback. Forwarded headers must be trusted only within the intended proxy deployment.
- Counters are in-memory, reset on restart, and limit admitted requests rather than guaranteeing billing limits.

### Responsive UI

- Adapt inputs, buttons, maps, and result cards for desktop and mobile layouts using CSS media queries.
- Provide a compact, vertically resizable AI input area.

## Application Screenshots

The following screenshots document the interface. Some were captured during earlier development and may show the smaller directory or earlier visual styling.

### AI Food Assistance — English

![English AI Query](screenshots/ai-query-english.png)

### Multilingual AI Assistance — Chinese

![Chinese AI Query](screenshots/ai-query-chinese.png)

### Browse All Boroughs

![All Boroughs](screenshots/all-boroughs.png)

### Filter by Borough — Manhattan

![Manhattan Filter](screenshots/manhattan-filter.png)

### Nearby Search and Interactive Map

![Nearby Search](screenshots/nearby-search.png)

### Mobile Responsive Design

![Mobile View](screenshots/mobile-view.png)

## Tech Stack

| Layer | Technologies |
| --- | --- |
| Frontend | HTML5, CSS3, JavaScript, Fetch API, Browser Geolocation API |
| Maps | Leaflet 1.9.4, OpenStreetMap |
| Backend | Java 21, Spring Boot 4.0.9, Spring Web MVC, Spring Data JPA |
| Database | MySQL 8.4 (local), MySQL 9 (Railway) |
| AI | Anthropic Claude API, Anthropic Java SDK 3.13.0, Claude Haiku 5.5 |
| AI response rendering | Marked, DOMPurify |
| Data processing | NYC HRA directory, US Census Geocoder, CSV, SQL |
| Testing | JUnit 5, Mockito, Maven, curl |
| Deployment | Railway (Spring Boot application and MySQL service) |
| Development | Maven Wrapper, IntelliJ IDEA, MySQL Workbench, Git, GitHub |

## Architecture

The application separates HTTP handling, business logic, persistence, and external AI integration.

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

- **Controllers:** Expose REST endpoints and validate incoming requests.
- **FoodResourceService:** Retrieves and filters resources, computes distances, and orders nearby matches.
- **DistanceCalculator:** Calculates geographic distance using the Haversine formula.
- **NearbyFoodResourceDTO:** Separates the nearby-search response contract from the persistence model and includes distance and service details.
- **RateLimitService:** Applies per-IP and global AI request limits.
- **ClaudeService:** Identifies borough keywords, assembles resource context, calls Claude, and handles integration errors.
- **Repository / model:** Manage persistence and resource records through JPA.

### Nearby Search Workflow

1. The user chooses a radius and permits access to browser geolocation.
2. JavaScript calls the nearby-resource API with latitude, longitude, and radius.
3. The backend validates parameters, computes distances, filters by radius, and sorts the DTO results.
4. The frontend updates the map markers and resource cards.

### AI Request Workflow

1. The user submits a food-assistance question.
2. `POST /api/ask` validates the question and applies rate limits.
3. `ClaudeService` matches borough keywords and retrieves the corresponding resource records (or an empty list if no borough is recognized).
4. The service constructs a system prompt with resource details and calls Claude.
5. The backend returns a plain-text Markdown response; the frontend converts it to HTML, sanitizes it, and displays it.

## REST API

| Method | Endpoint | Purpose |
| --- | --- | --- |
| `GET` | `/resources` | List all food resources |
| `GET` | `/resources?borough=Manhattan` | Filter by borough |
| `GET` | `/resources/nearby?latitude=40.75&longitude=-73.99&radius=3` | Find nearby resources (radius in miles) |
| `POST` | `/api/ask` | Ask the AI assistant a food-assistance question |

Nearby search validates latitude between -90 and 90, longitude between -180 and 180, and radius between 0.1 and 25 miles. Nearby responses contain resource fields and a distance in miles.

**Example AI request:**

```bash
curl -i -X POST http://localhost:8080/api/ask \
  -H 'Content-Type: application/json' \
  -d '{"question":"Where can I find free food in Queens?"}'
```

| AI endpoint status | Meaning |
| --- | --- |
| `200 OK` | Successful request (plain-text Markdown) |
| `400 Bad Request` | Missing, blank, or overly long question |
| `429 Too Many Requests` | Request limit exceeded |
| `503 Service Unavailable` | AI service error or temporary unavailability |

## Resource Data and Verification

**Source:** [NYC HRA active food provider directory](https://www.nyc.gov/assets/hra/downloads/pdf/services/efap/CFC_ACTIVE.pdf), snapshot dated **December 4, 2026**.

| Borough | Imported service records |
| --- | ---: |
| Brooklyn | 182 |
| Queens | 118 |
| Bronx | 105 |
| Manhattan | 98 |
| Staten Island | 24 |
| **Total** | **527** |

### Data preparation

1. Extracted 580 service records from the source directory.
2. Standardized borough names and broad service categories while retaining source IDs and service-type codes.
3. Geocoded addresses with the [US Census Geocoder](https://geocoding.geo.census.gov/geocoder/) using the Public_AR_Current benchmark.
4. Imported 527 exact-match records with matching ZIP codes and plausible NYC coordinates. Excluded 36 non-exact and 17 unmatched records for further review.
5. Added a unique constraint on source IDs to prevent duplicate official records. Archived the ten original directory records locally and on Railway before removing them from the active directory, after confirming that their corresponding organizations were represented in the new dataset.

The 527 records represent **services, not necessarily 527 unique organizations or addresses**. Each may contain an organization name, borough, address, ZIP code, coordinates, source ID, source type, normalized type, days, hours, and phone number.

Coordinates are address estimates rather than verified distribution entrances or travel distances. Schedules and contact details are from a dated source and are not verified in real time; missing details remain unavailable. For example, `SAT (2,4)` denotes the second and fourth Saturdays of the month. Eligibility and other conditions may not be included. Confirm directly with providers before visiting.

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

The version 2.0 `sql/init.sql` creates the database, defines the expanded 13-column resource schema, and inserts 527 official service records. Use it **only against a fresh database with no existing food_resources table**.

```bash
mysql -u root -p < sql/init.sql
```

Verify that both the total count and official-source count are 527. The insert section was validated during the cloud migration; the full fresh-database initialization script has not been independently tested end to end. Do not use this initialization script to migrate an existing database; back up and migrate the schema and data separately. Never drop a populated production database for the sake of initialization.

### 3. Configure credentials

| Variable | Purpose |
| --- | --- |
| `DB_URL` | JDBC connection URL (default: `jdbc:mysql://localhost:3306/community_food_finder`) |
| `DB_USERNAME` | MySQL username (default: `root`) |
| `DB_PASSWORD` | Password for the configured MySQL account |
| `ANTHROPIC_API_KEY` | Anthropic API key used by the backend |
| `PORT` | HTTP server port (default: `8080`) |

Set the variables in the IDE's run configuration or shell session. Local defaults are defined in `src/main/resources/application.properties`. A dedicated, least-privilege database account is recommended for deployment.

**Never commit real credentials, .env files, or IDE run configurations containing secrets.**

### 4. Build and run

```bash
./mvnw clean package
./mvnw spring-boot:run
```

Open **http://localhost:8080** in a browser.

## Cloud Deployment

Version 2.0 runs on Railway with a Java 21 application service and a MySQL 9 service, deployed from the GitHub main branch. Environment variables provide JDBC connection details, the Anthropic API key, and the assigned HTTP port.

- Live application: [NYC Food Finder](https://nyc-food-finder-production.up.railway.app/)
- Source code: [GitHub repository](https://github.com/candyhu-nyc/nyc-food-finder)

### Production rollout

- Backed up all 10 legacy records and updated the existing database schema.
- Imported 527 official-source records through an encrypted Railway CLI connection without enabling public MySQL access.
- Removed the 10 superseded records from the active directory after checking the backup and import counts; committed the change after verifying both total and official-source counts were 527.
- Pushed application commit `4a1487f` to GitHub; Railway reported a successful, active deployment.
- Completed basic post-deployment browser checks for the public application.

The public demo depends on hosting and API availability. AI requests may be limited or unavailable without preventing use of the resource directory when the application and database are operational.

## Testing

### Automated tests

**Local Maven result: 21 tests passed, 0 failures, 0 errors, 0 skipped.**

```bash
./mvnw test
```

The test suite includes Spring Boot context loading, resource controller tests, rate-limiting tests, and a nearby-resource DTO test for type, days, hours, phone, and distance.

The `RateLimitServiceTest` suite contains ten tests covering:

- First request allowance, sixth-request rejection, and independent client-IP limits.
- 60-second window expiry, global and daily limits, and 24-hour window reset.
- Maximum tracked-IP capacity, cleanup of expired entries, and concurrent requests.

Mockito is used to control time without waiting for real windows to expire. Run the isolated suite with:

```bash
./mvnw -Dtest=RateLimitServiceTest test
```

### Manual functional and regression checks

| Scenario | Local result |
| --- | --- |
| Five-borough filtering, map/list updates | Passed |
| Nearby radius selection and distance sorting | Passed |
| Service details in resource cards | Passed |
| English, Chinese, and Spanish AI queries | Passed on tested examples |
| Missing borough clarification | Passed |
| Missing phone number | Correctly stated unavailable |
| Unknown organization and request to fabricate details | Did not invent organization details in tested examples |
| Approved NYC311 fallback | Observed in tested response |
| AI response completeness | Improved by raising output cap and requesting concise results |

Sample English, Chinese, and Spanish AI recommendations were compared against the imported source data. These examples cannot establish accuracy for every request.

Earlier development also included direct `curl` validation of blank and oversized AI questions, mobile layouts, geolocation error handling, and cloud rate-limit checks. The version 2.0 deployment was separately smoke-tested through the public website: resource list and map display, borough filtering, geolocation-based nearby results, and a Chinese AI query were reported working. These checks are not exhaustive; the full automated suite was run locally, and earlier cloud rate-limit tests do not establish comprehensive security.

## Responsible AI, Security, and Limitations

- The assistant is grounded in a dated, incomplete directory. Its responses may still be inaccurate, incomplete, or misleading; prompt instructions are not a guarantee of factuality or security.
- The source contains published schedules, not live opening status. Users should confirm hours, availability, eligibility, and contact information before visiting.
- Borough selection uses simple keyword matching: it does not reliably recognize every language, neighborhood, spelling variant, ZIP code, or multi-borough query.
- AI requests are stateless. The assistant does not retain conversation history or calculate nearby distances; users should include the borough in each resource query and use the separate map-based near-me feature for distance search.
- The frontend sanitizes rendered Markdown. Backend input validation, request throttling, and an output-token cap help reduce abuse, but authentication, persistent/distributed limits, comprehensive monitoring, guaranteed spending controls, and extensive security assessments are not implemented.
- A max-token response can still be truncated; a prompt-based answer-length preference is not a hard output guarantee.
- Credentials are read from environment variables; dependencies and proxy trust settings should be reviewed regularly.
- This is a learning and portfolio MVP, not a comprehensive or real-time emergency services directory.

## Future Improvements

- Establish a repeatable data-refresh and verification pipeline, review the 53 excluded records, and expand to additional cities.
- Improve schedule formatting, accessibility, and contact information, and add eligibility details when available.
- Add ZIP code and organization-name search, more robust multilingual intent detection, and optional conversation context.
- Improve map marker clustering and consider indexed, database-backed geospatial queries as the directory grows.
- Expand automated test coverage for service logic, API integration, and AI output verification.
- Add deployment monitoring, persistent/distributed rate limiting, and API cost controls.

## AI-Assisted Development

This project was built through an AI-assisted development workflow. AI tools supported architecture discussions, coding guidance, debugging, documentation, and prompt engineering. My work included defining the problem and requirements, configuring the Java/MySQL environment, implementing and integrating features with guidance, preparing and importing the official dataset, testing functionality, troubleshooting errors, and reviewing AI-generated output.

The project helped me practice Java backend development, REST API design, database integration and migration, geographic algorithms, concurrent request handling, automated testing, cloud deployment, and responsible AI development.

## Project Evolution

| Version | Scope |
| --- | --- |
| **1.0** | MySQL-backed resource browsing, REST API, borough filtering, initial AI integration, and a Railway deployment |
| **2.0** | 527 official service records across five boroughs, geocoding, location-based discovery, DTO responses, input validation, multilingual database-grounded AI, responsive UI, rate limiting, 21 passing local automated tests, and successful Railway production deployment |

---

*This project is a learning and portfolio application. It is not affiliated with the listed food assistance organizations.*
