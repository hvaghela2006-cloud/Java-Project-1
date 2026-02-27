# Personalized News Aggregator

A Java CLI application that delivers a personalized news feed by cross-referencing a user's stored MySQL category preferences with live data from [NewsAPI.org](https://newsapi.org).

---

## Prerequisites

| Tool | Minimum Version |
|------|----------------|
| Java JDK | 17 |
| Apache Maven | 3.6 |
| MySQL Server | 8.0 |
| NewsAPI Key | Free tier |

Get a free API key at **https://newsapi.org/register**

---

## Project Structure

```
OOP JAVA PROJECT/
├── pom.xml
├── schema.sql
└── src/main/java/com/newsaggregator/
    ├── NewsAggregatorApp.java        ← CLI entry point
    ├── model/
    │   ├── User.java
    │   ├── UserPreference.java
    │   ├── NewsArticle.java
    │   └── NewsResponse.java
    ├── service/
    │   ├── DatabaseService.java
    │   ├── AuthService.java
    │   └── NewsService.java
    └── engine/
        └── PersonalizationEngine.java
```

---

## Setup Steps

### Step 1 — Database Setup

```bash
mysql -u root -p < schema.sql
```

Verify with:
```sql
USE news_aggregator;
SHOW TABLES;
-- Expected: preferences, users
```

### Step 2 — Configure Credentials

**`DatabaseService.java`** — update these constants:
```java
private static final String DB_USER     = "root";        // your MySQL username
private static final String DB_PASSWORD = "yourpassword"; // your MySQL password
```

**`NewsService.java`** — update:
```java
private static final String NEWS_API_KEY = "YOUR_API_KEY_HERE"; // from newsapi.org
```

### Step 3 — Build

```bash
mvn clean package -q
```

This produces `target/news-aggregator-1.0.jar` (fat JAR with all dependencies).

### Step 4 — Run

```bash
java -jar target/news-aggregator-1.0.jar
```

---

## Usage

```
═════════════════════════════════════════════════════════════════
  PERSONALIZED NEWS AGGREGATOR v1.0

  MAIN MENU
  [1] Register
  [2] Login
  [3] Exit

  USER MENU  (username)
  [1] View My Preferences
  [2] Add a Preference         (technology | sports | business | ...)
  [3] Remove a Preference
  [4] View My Personalised Feed
  [5] Logout
```

---

## Supported Categories

`technology` · `sports` · `business` · `entertainment` · `health` · `science`

---

## Error Handling

| HTTP Code | Meaning | App Response |
|-----------|---------|-------------|
| 401 | Invalid API Key | Prints clear message, does not crash |
| 429 | Rate Limit Exceeded | Prints clear message, does not crash |
| Network Error | No internet / timeout | Prints message, skips that category |

---

## Security Notes

- Passwords are hashed with **SHA-256** before storage — never stored in plain text.
- All database queries use **PreparedStatements** to prevent SQL injection.
- Duplicate preferences are handled via a **UNIQUE constraint** in MySQL.

---

## Technologies Used

- **Java 17** — core language
- **JDBC** — MySQL connectivity via `DriverManager`
- **Gson 2.10.1** — JSON deserialisation of NewsAPI responses
- **MySQL Connector/J 8.0.33** — JDBC driver
- **Maven Shade Plugin** — fat JAR packaging
