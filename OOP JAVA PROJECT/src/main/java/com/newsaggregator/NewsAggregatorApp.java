package com.newsaggregator;

import com.newsaggregator.engine.PersonalizationEngine;
import com.newsaggregator.model.NewsArticle;
import com.newsaggregator.model.User;
import com.newsaggregator.model.UserPreference;
import com.newsaggregator.service.AuthService;
import com.newsaggregator.service.DatabaseService;
import com.newsaggregator.service.NewsService;

import java.util.List;
import java.util.Scanner;

/**
 * NewsAggregatorApp — CLI entry point for the Personalized News Aggregator.
 *
 * Menu flow:
 *  ┌─────────────────────────────────┐
 *  │  MAIN MENU                      │
 *  │  [1] Register  [2] Login        │
 *  │  [3] Exit                       │
 *  └──────────────┬──────────────────┘
 *                 │ (after login)
 *  ┌──────────────▼──────────────────┐
 *  │  USER MENU                      │
 *  │  [1] View Preferences           │
 *  │  [2] Add Preference             │
 *  │  [3] Remove Preference          │
 *  │  [4] View My Personalised Feed  │
 *  │  [5] Logout                     │
 *  └─────────────────────────────────┘
 *
 * Supported categories: technology | sports | business |
 *                        entertainment | health | science
 */
public class NewsAggregatorApp {

    // ── Services (wired up in main) ───────────────────────────────────────────
    private static DatabaseService      dbService;
    private static AuthService          authService;
    private static NewsService          newsService;
    private static PersonalizationEngine engine;

    private static final Scanner scanner = new Scanner(System.in);

    // ── Display constants ─────────────────────────────────────────────────────
    private static final String DIVIDER      = "═".repeat(65);
    private static final String THIN_DIVIDER = "─".repeat(65);
    private static final int    DESC_LIMIT   = 120; // max chars for descriptions

    // Valid categories for preference selection
    private static final List<String> CATEGORIES = List.of(
            "technology", "sports", "business",
            "entertainment", "health", "science"
    );

    // ─────────────────────────────────────────────────────────────────────────

    public static void main(String[] args) {
        printBanner();

        // ── Initialise services ───────────────────────────────────────────────
        try {
            dbService   = DatabaseService.getInstance();
            authService = new AuthService(dbService);
            newsService = new NewsService();
            engine      = new PersonalizationEngine(dbService, newsService);
        } catch (RuntimeException e) {
            System.err.println("\n[ERROR] Failed to initialise application:");
            System.err.println(e.getMessage());
            System.err.println("\nHint: Confirm MySQL is running and credentials in "
                    + "DatabaseService.java are correct.");
            System.exit(1);
        }

        // ── Main application loop ─────────────────────────────────────────────
        boolean running = true;
        while (running) {
            printMainMenu();
            String choice = readInput("Enter choice: ");

            switch (choice) {
                case "1" -> handleRegister();
                case "2" -> handleLogin();
                case "3" -> running = false;
                default  -> System.out.println("  ⚠  Invalid option. Please enter 1, 2, or 3.");
            }
        }

        // ── Graceful shutdown ─────────────────────────────────────────────────
        System.out.println("\n" + DIVIDER);
        System.out.println("  Thank you for using Personalized News Aggregator. Goodbye!");
        System.out.println(DIVIDER);
        dbService.closeConnection();
        scanner.close();
    }

    // ═════════════════════════════════════════════════════════════════════════
    //  MAIN MENU HANDLERS
    // ═════════════════════════════════════════════════════════════════════════

    /** Prompts for and processes new user registration. */
    private static void handleRegister() {
        System.out.println("\n" + THIN_DIVIDER);
        System.out.println("  USER REGISTRATION");
        System.out.println(THIN_DIVIDER);

        String username = readInput("  Username      : ");
        String password = readInput("  Password (min 6 chars): ");
        String email    = readInput("  Email         : ");

        boolean success = authService.register(username, password, email);
        if (success) {
            System.out.println("\n  ✔  Registration successful! You can now log in.");
        } else {
            System.out.println("\n  ✘  Registration failed. "
                    + "Username or email is already taken.");
        }
    }

    /** Prompts for credentials, authenticates, then enters the User Menu loop. */
    private static void handleLogin() {
        System.out.println("\n" + THIN_DIVIDER);
        System.out.println("  LOGIN");
        System.out.println(THIN_DIVIDER);

        String username = readInput("  Username: ");
        String password = readInput("  Password: ");

        User user = authService.login(username, password);
        if (user == null) {
            System.out.println("\n  ✘  Login failed. Invalid username or password.");
            return;
        }

        System.out.println("\n  ✔  Welcome back, " + user.getUsername() + "!");
        runUserMenu(user);
    }

    // ═════════════════════════════════════════════════════════════════════════
    //  USER MENU (post-login)
    // ═════════════════════════════════════════════════════════════════════════

    /**
     * Displays the user-specific menu and dispatches to the appropriate handler.
     *
     * @param user the currently authenticated user
     */
    private static void runUserMenu(User user) {
        boolean loggedIn = true;
        while (loggedIn) {
            printUserMenu(user.getUsername());
            String choice = readInput("Enter choice: ");

            switch (choice) {
                case "1" -> handleViewPreferences(user);
                case "2" -> handleAddPreference(user);
                case "3" -> handleRemovePreference(user);
                case "4" -> handleViewFeed(user);
                case "5" -> {
                    loggedIn = false;
                    System.out.println("\n  ✔  Logged out successfully.");
                }
                default -> System.out.println("  ⚠  Invalid option. Enter 1–5.");
            }
        }
    }

    private static void handleViewPreferences(User user) {
        List<UserPreference> prefs = dbService.getUserPreferences(user.getId());

        System.out.println("\n" + THIN_DIVIDER);
        System.out.println("  YOUR PREFERENCES");
        System.out.println(THIN_DIVIDER);

        if (prefs.isEmpty()) {
            System.out.println("  No preferences saved yet. Add one from the menu.");
        } else {
            for (int i = 0; i < prefs.size(); i++) {
                System.out.printf("  %d. %s%n", i + 1, prefs.get(i).getCategory());
            }
        }
    }

    private static void handleAddPreference(User user) {
        System.out.println("\n" + THIN_DIVIDER);
        System.out.println("  ADD PREFERENCE");
        System.out.println(THIN_DIVIDER);
        System.out.println("  Available categories:");

        for (int i = 0; i < CATEGORIES.size(); i++) {
            System.out.printf("    [%d] %s%n", i + 1, CATEGORIES.get(i));
        }

        String input = readInput("  Choose a number (or 0 to cancel): ");
        int idx;
        try {
            idx = Integer.parseInt(input.trim());
        } catch (NumberFormatException e) {
            System.out.println("  ⚠  Invalid input.");
            return;
        }

        if (idx == 0) return;
        if (idx < 1 || idx > CATEGORIES.size()) {
            System.out.println("  ⚠  Please choose a number between 1 and " + CATEGORIES.size());
            return;
        }

        String category = CATEGORIES.get(idx - 1);
        boolean saved = dbService.savePreference(user.getId(), category);
        if (saved) {
            System.out.println("  ✔  Preference '" + category + "' added.");
        } else {
            System.out.println("  ⚠  You already have '" + category + "' in your preferences.");
        }
    }

    /** Lets the user remove an existing category preference. */
    private static void handleRemovePreference(User user) {
        List<UserPreference> prefs = dbService.getUserPreferences(user.getId());

        System.out.println("\n" + THIN_DIVIDER);
        System.out.println("  REMOVE PREFERENCE");
        System.out.println(THIN_DIVIDER);

        if (prefs.isEmpty()) {
            System.out.println("  No preferences to remove.");
            return;
        }

        for (int i = 0; i < prefs.size(); i++) {
            System.out.printf("  [%d] %s%n", i + 1, prefs.get(i).getCategory());
        }

        String input = readInput("  Choose number to remove (or 0 to cancel): ");
        int idx;
        try {
            idx = Integer.parseInt(input.trim());
        } catch (NumberFormatException e) {
            System.out.println("  ⚠  Invalid input.");
            return;
        }

        if (idx == 0) return;
        if (idx < 1 || idx > prefs.size()) {
            System.out.println("  ⚠  Please choose a number between 1 and " + prefs.size());
            return;
        }

        String category = prefs.get(idx - 1).getCategory();
        boolean removed = dbService.deletePreference(user.getId(), category);
        if (removed) {
            System.out.println("  ✔  Preference '" + category + "' removed.");
        } else {
            System.out.println("  ⚠  Could not remove preference (already gone?).");
        }
    }

    /**
     * Fetches and displays the personalised article feed for the user.
     * Articles are numbered and each shows: title, source, date, description, URL.
     */
    private static void handleViewFeed(User user) {
        System.out.println("\n" + DIVIDER);
        System.out.println("  PERSONALISED NEWS FEED — " + user.getUsername().toUpperCase());
        System.out.println(DIVIDER);

        List<NewsArticle> feed = engine.getPersonalizedFeed(user.getId());

        if (feed.isEmpty()) {
            System.out.println("\n  No articles to display. "
                    + "Check your preferences or API key.");
            return;
        }

        System.out.println();
        for (int i = 0; i < feed.size(); i++) {
            NewsArticle article = feed.get(i);

            // ── Article header ────────────────────────────────────────────
            System.out.printf("  [%d] %s%n", i + 1, article.getTitle());

            // Source and date
            String sourceName = (article.getSource() != null
                    && article.getSource().getName() != null)
                    ? article.getSource().getName()
                    : "Unknown Source";
            System.out.printf("      Source : %-30s | Published: %s%n",
                    sourceName, formatDate(article.getPublishedAt()));

            // Description (truncated for readability)
            if (article.getDescription() != null && !article.getDescription().isBlank()) {
                System.out.println("      " + truncate(article.getDescription(), DESC_LIMIT));
            }

            // URL
            if (article.getUrl() != null) {
                System.out.println("      🔗 " + article.getUrl());
            }

            System.out.println(THIN_DIVIDER);
        }

        System.out.printf("%n  Total: %d article(s)%n%n", feed.size());
    }

    // ═════════════════════════════════════════════════════════════════════════
    //  UI HELPERS
    // ═════════════════════════════════════════════════════════════════════════

    private static void printBanner() {
        System.out.println(DIVIDER);
        System.out.println("  ██████████████████████████████████████████████");
        System.out.println("  ██   PERSONALIZED NEWS AGGREGATOR v1.0      ██");
        System.out.println("  ██   Powered by NewsAPI.org & MySQL          ██");
        System.out.println("  ██████████████████████████████████████████████");
        System.out.println(DIVIDER);
    }

    private static void printMainMenu() {
        System.out.println("\n" + THIN_DIVIDER);
        System.out.println("  MAIN MENU");
        System.out.println(THIN_DIVIDER);
        System.out.println("  [1] Register");
        System.out.println("  [2] Login");
        System.out.println("  [3] Exit");
        System.out.println(THIN_DIVIDER);
    }

    private static void printUserMenu(String username) {
        System.out.println("\n" + THIN_DIVIDER);
        System.out.println("  USER MENU  (" + username + ")");
        System.out.println(THIN_DIVIDER);
        System.out.println("  [1] View My Preferences");
        System.out.println("  [2] Add a Preference");
        System.out.println("  [3] Remove a Preference");
        System.out.println("  [4] View My Personalised Feed");
        System.out.println("  [5] Logout");
        System.out.println(THIN_DIVIDER);
    }

    /**
     * Reads a trimmed line from stdin, re-printing the prompt on empty input.
     *
     * @param prompt the text to show before the cursor
     * @return non-null trimmed string (may be empty if user hits enter twice)
     */
    private static String readInput(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    /**
     * Truncates a string to {@code maxLen} characters and appends "…" if cut.
     *
     * @param text   source string
     * @param maxLen maximum character length
     * @return truncated string
     */
    private static String truncate(String text, int maxLen) {
        if (text.length() <= maxLen) return text;
        return text.substring(0, maxLen - 1) + "…";
    }

    /**
     * Converts an ISO-8601 timestamp ("2024-02-25T12:00:00Z") to a simple date
     * string ("2024-02-25"). Falls back to the raw value if format is unexpected.
     *
     * @param isoDate raw ISO-8601 string from the NewsAPI response
     * @return formatted date string
     */
    private static String formatDate(String isoDate) {
        if (isoDate == null) return "N/A";
        return isoDate.length() >= 10 ? isoDate.substring(0, 10) : isoDate;
    }
}
