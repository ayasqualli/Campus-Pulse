# Campus Pulse | Full application

Complete Spring Boot backend and responsive Campus Pulse web frontend. The default local profile uses persistent H2 storage and does not need MySQL, Firebase, Gmail, Google credentials, Node.js, or a separate frontend server.

## Run locally

Requirements: JDK 17 or 21, internet access on the first run (Maven and dependencies), and a free TCP port 8080.

Linux/macOS/WSL:

```bash
chmod +x start.sh mvnw
./start.sh
```

Windows PowerShell:

```powershell
.\start.cmd
```

Open http://localhost:8080. Leave the terminal running. Press Ctrl+C to stop. On subsequent starts the embedded database retains accounts, bookmarks, events, tickets, and other records in `data/`. Uploaded posters are kept in `uploads/`.

### Local test accounts

All accounts below have password `CampusPulse2026!`. They are seeded only in the local profile, on first use. Seeded content is illustrative, not real campus or career information.

| Email | Role |
|---|---|
| student@campuspulse.test | Student |
| club@campuspulse.test | Club leader |
| admin@campuspulse.test | Student activities admin |
| career@campuspulse.test | Career staff |

You may also register a new student account from the login screen. Use the seeded accounts rather than the separate offline demo to exercise real API calls and persistent data.

## Example workflow

1. Sign in as club leader, create an event in Management.
2. Sign out and sign in as admin, approve the pending event.
3. Sign in as student, find the event, save it, register and open the QR ticket. Calendar export downloads an ICS file.
4. Sign in as the owning club leader or admin, enter the ticket code in Management, then view attendance statistics.
5. Publish announcements as admin and career opportunities as career staff.

## Verification

With the app running in the local profile, open another terminal at the project root and run `python3 scripts/smoke_test.py` (Windows: `py scripts/smoke_test.py`). This creates persistent test records. To run the included Java unit tests use `./mvnw test` or `mvnw.cmd test`.

Packaging validation: JS syntax, shell syntax, Python syntax and ZIP integrity checked. A Maven build was attempted but dependency downloads were blocked by network/DNS restrictions in the packaging environment. Java compilation and live HTTP tests could not be executed there; run the commands above to confirm locally. No precompiled JAR is supplied.

## Optional external integrations

- MySQL: create the database, set `DB_URL`, `DB_USER`, `DB_PASSWORD`, and `SPRING_PROFILES_ACTIVE=mysql` before starting. This profile does not seed test accounts. Existing data can be used if schema-compatible.
- Gmail/SMTP: set `MAIL_ENABLED=true`, `MAIL_USERNAME`, `MAIL_PASSWORD`, optionally `MAIL_HOST` and `MAIL_PORT`. Email failures are logged rather than aborting the local workflow. In-app notifications remain available without SMTP.
- Firebase: set `FIREBASE_ENABLED=true` and `FIREBASE_SERVICE_ACCOUNT_PATH` to a valid service-account JSON file. Browser push subscriptions are not implemented; server-side delivery to previously registered device tokens is supported.
- Google Calendar: set `GOOGLE_CLIENT_ID`, `GOOGLE_CLIENT_SECRET` and optionally `GOOGLE_REDIRECT_URI`, and register the callback in Google Cloud. Without these values, Google authorization returns a clear unavailable response. ICS export does not require Google.
- JWT: optionally set `JWT_SECRET` to a long random value of at least 32 bytes. The default generates a fresh cryptographic key at startup, so existing sessions must log in again after restart.
- Port: `PORT=8081 ./start.sh` (set `GOOGLE_REDIRECT_URI` accordingly if using Google).

## Scope and security

Local development only. The server binds to 127.0.0.1 by default; do not expose seeded privileged accounts publicly. For a clean local database without seeded accounts, stop the server, back up or remove the data directory, and start with `CAMPUS_SEED=false`. Do not reuse the sample password in a deployed instance. Production requires access control review, secrets management, TLS, database migration/backup strategy, and an integration/security test pass.

This package uses the original backend design, the logo-derived frontend, an embedded DB and optional cloud services. The Maven wrapper is pinned to 3.9.11 and Spring Boot to 4.0.0 for a known release baseline (original project declared 4.2.0). Existing test accounts and sample data are added, not imported from the original database. Original machine-specific database credentials, build artifacts, and IDE files have been excluded. There is no camera QR scanner, browser push subscription, or event edit/resubmission endpoint in the original API; the management view permits feedback but not resubmission. No external credentials are bundled.
