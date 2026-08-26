# Email Task Converter

A small Spring Boot app that turns your Gmail inbox into a lightweight,
trackable task list. You sign in with your Google account, the app pulls
your recent messages via the Gmail API, extracts each one into a `Task`
(subject, sender, category, read status, etc.), saves it to MySQL, and
shows the result on a simple web dashboard.

It started as a way to learn the OAuth2 authorization code flow with
Spring Security, and grew into a small end-to-end pipeline: **OAuth2
login → Gmail API → extraction → persistence → dashboard**.

## Features

- Google OAuth2 login (`spring-boot-starter-oauth2-client`, Spring
  Security's `oauth2Login()` handles the whole redirect/callback flow)
- Gmail API integration — lists recent messages, then fetches
  subject/sender/snippet metadata for each one
- Extraction layer that turns raw Gmail JSON into a clean `Task` model
  (category derived from Gmail labels, read/unread state, etc.)
- Persistence via Spring Data JPA + MySQL (upserts by Gmail message ID,
  so re-fetching the same message never creates a duplicate row)
- A Thymeleaf dashboard listing all tasks, with unread ones bolded

## Tech stack

- Java 17, Spring Boot 3.3.4, Maven
- Spring Security OAuth2 Client
- Spring Data JPA + MySQL
- Thymeleaf

## Setup

### 1. Google Cloud Console

1. Go to console.cloud.google.com and sign in with your Gmail account.
2. Create a new project.
3. APIs & Services → Library → search "Gmail API" → Enable.
4. APIs & Services → OAuth consent screen → User type: **External**.
   Fill in app name and your email as support/developer contact. Leave
   publishing status as **Testing** — this skips Google's review
   process, but only test users you explicitly add can sign in.
5. On the same screen, add your own Gmail address under **Test users**.
6. APIs & Services → Credentials → Create Credentials → OAuth client ID
   → Application type: **Web application**. Add this exact redirect URI:
   ```
   http://localhost:8080/login/oauth2/code/google
   ```
7. Copy the **Client ID** and **Client Secret** shown after creation.

### 2. MySQL

Create a dedicated database and user (don't use `root` for the app):

```sql
CREATE DATABASE emailtask_db CHARACTER SET utf8mb4;
CREATE USER 'emailtask_app'@'localhost' IDENTIFIED BY 'your-password';
GRANT ALL PRIVILEGES ON emailtask_db.* TO 'emailtask_app'@'localhost';
FLUSH PRIVILEGES;
```

### 3. Environment variables

```bash
export GOOGLE_CLIENT_ID="your-client-id"
export GOOGLE_CLIENT_SECRET="your-client-secret"
export DB_USERNAME="emailtask_app"
export DB_PASSWORD="your-password"
```

### 4. Run

```bash
mvn spring-boot:run
```

## Usage

1. Visit `http://localhost:8080/api/mailbox/mine?top=5` — this signs you
   in with Google (first visit only), fetches your 5 most recent
   messages, extracts them into `Task`s, and saves them to MySQL.
2. Visit `http://localhost:8080/dashboard` to see the saved tasks in a
   table, unread ones shown in bold.

## How it works

```
Gmail API (OAuth2) → TaskExtractor → Task (JPA entity) → MySQL
                                                             │
                                          DashboardController ┘
                                                  │
                                            Thymeleaf view
```

- `MailboxController` handles the Gmail fetch: one call to list message
  IDs, then one call per message for metadata (Gmail's API is ID-first,
  unlike Microsoft Graph which returns full message data in a single
  call with `$select`).
- `TaskExtractor` converts each raw Gmail JSON message into a `Task` —
  pulling subject/sender out of `payload.headers`, deriving `category`
  from the `CATEGORY_*` label, and `read` from the presence of the
  `UNREAD` label.
- `TaskRepository` (Spring Data JPA) persists `Task`s, using Gmail's own
  message ID as the primary key — so fetching the same message twice
  updates the existing row instead of duplicating it.
- `DashboardController` reads everything back with `findAll()` and hands
  it to a Thymeleaf template for rendering.

## Known limitations

- Fetching only happens when someone visits `/api/mailbox/mine` — there's
  no background polling yet, so messages that arrive while nobody visits
  that URL simply aren't picked up until the next visit (and only the
  most recent `top` messages are considered, so a long gap could skip
  older unfetched messages).
- No UI yet for changing a task's `status` or `assignedTo` — those fields
  exist on the model but can only be set programmatically for now.
- `ddl-auto=update` auto-manages the schema, which is convenient for a
  project this size but isn't how you'd manage schema changes in a real
  production app (migrations via Flyway/Liquibase would be the next step).
