# Smart Lost and Found

A JavaFX desktop application for managing lost and found item reports, finding potential matches and handling ownership claims. Developed as an Object-Oriented Programming II team project at Antonine University (Fall 2026).

## Features

- User registration, login, and user/admin role permissions.
- Create, search, filter, and manage lost/found reports with categories and photos.
- Rule-based matching that compares category, description keywords, color/brand, dates, and location using weighted similarity scores.
- Ownership claim submission, review, status updates, history, and notifications.
- JavaFX dashboard with overview statistics and return-rate visualization.
- JSON import/export with format validation, sample input files, and keyboard shortcuts.

## My contribution

**Batoul Atris:** Matching and claims modules, including the matching service, match persistence and UI, and the ownership claim workflow.

The dashboard and JSON functionality were developed by the project teammate. The repository preserves the full team application.

## Technology

Java 21, JavaFX, MySQL, JDBC, Maven, Gson, JSON, JUnit 5.

The source separates domain classes, business services, data-access classes, and JavaFX views.

| Component | Examples |
| --- | --- |
| Domain | `ItemReport`, `LostReport`, `FoundReport`, `Claim`, `MatchResult` |
| Business logic | `MatchingService`, `ClaimService`, `ReportService` |
| Persistence | `MatchDatabase`, `ClaimDatabase`, `ReportDatabase`, `DbConnection` |
| JavaFX interface | `MatchView`, `ClaimFormView`, `ClaimListView`, `DashboardView` |
| JSON | `JsonService`, `ReportJson`, `ReportExport` |

## Database

The author-provided MySQL schema is included in [database/schema.sql](database/schema.sql). It creates the eight relational tables and initializes four item categories. The original personal accounts, password hashes, salts, sample reports and history records were deliberately excluded; register fresh local demo users to explore the workflows.

## Run locally

Use an empty development database that does not contain real reports or personal information.

1. Install JDK 21, Maven, and MySQL.
2. Import `database/schema.sql` into a fresh MySQL installation using MySQL Workbench (open the SQL file and execute it) or the command-line client. The script creates `lostfound` and its tables; it does not drop an existing database. Do not run it against an existing populated database.
3. Set the connection variables for your local database. For example in PowerShell:

   ```powershell
   $env:DB_URL = "jdbc:mysql://localhost:3306/lostfound"
   $env:DB_USER = "root"
   $env:DB_PASSWORD = "your-local-password"
   ```

4. Run from the repository root:

   ```sh
   mvn clean javafx:run
   ```

   The Maven configuration launches `org.example.Main`.

### Demo users

Register test accounts through the JavaFX registration screen (the application generates password hashes and salts). To demonstrate the admin views, promote one of your own local test accounts before logging in:

```sql
USE lostfound;
UPDATE users SET role = 'ADMIN' WHERE username = 'demo_admin';
```

Replace `demo_admin` with the username of the test account that you have registered. Create separate users to try lost/found reports and ownership claims.

## Testing

```sh
mvn test
```

The original project includes a JUnit test class for dashboard/JSON behavior and example JSON inputs in `json-samples/` (including valid, invalid, missing-report, unsupported-version and malformed inputs).

## Portfolio preparation

The hardcoded database credentials were replaced with environment-based configuration; local report photos and IDE/build artifacts were excluded. The original source and tests were otherwise retained. This project has not been built or run in this preparation environment because Maven and a running MySQL instance were unavailable. The SQL schema has now been added and reviewed against the database-access code, but was not executed. It is an academic demonstration, not production-ready authentication or data handling.
