package com.newsaggregator.service;

import com.google.gson.Gson;
import com.newsaggregator.model.NewsResponse;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Set;

/**
 * NewsService — fetches live news from NewsAPI.org and deserialises responses.
 *
 * Features:
 *  - Category filtering (technology, sports, business, entertainment, health, science)
 *  - Explicit handling of HTTP 401 (invalid API key) and 429 (rate limit)
 *  - Connection and read timeouts to prevent indefinite blocking
 *  - Stateless — safe to call from multiple places without synchronisation
 *
 * ⚠  CONFIGURATION REQUIRED: replace NEWS_API_KEY with your free key from
 *    https://newsapi.org/register
 */
public class NewsService {

    // ── Configuration ─────────────────────────────────────────────────────────
    private static final String NEWS_API_KEY  = "9119b2c8f7c24b53a7063a7e6abbdc53"; 
    private static final String BASE_URL      = "https://newsapi.org/v2/top-headlines";
    private static final String COUNTRY       = "us";
    private static final int    PAGE_SIZE     = 10; // articles per category request
    private static final int    CONNECT_TIMEOUT_MS = 5_000;
    private static final int    READ_TIMEOUT_MS    = 10_000;

    /** Supported categories — validated before sending to the API. */
    private static final Set<String> VALID_CATEGORIES = Set.of(
            "technology", "sports", "business",
            "entertainment", "health", "science"
    );

    private final Gson gson = new Gson();

    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Fetches the top headlines for a given category from NewsAPI.
     *
     * @param category a supported category string (case-insensitive)
     * @return a {@link NewsResponse} containing the article list, or {@code null}
     *         on API/network error (error message already printed to stderr)
     */
    public NewsResponse fetchTopHeadlines(String category) {
        // Validate category before making a network call
        String lowerCategory = category.toLowerCase().trim();
        if (!VALID_CATEGORIES.contains(lowerCategory)) {
            System.err.println("[News] Unknown category: '" + category + "'. "
                    + "Valid options: " + VALID_CATEGORIES);
            return null;
        }

        // Build the request URL
        String urlString = BASE_URL
                + "?country=" + COUNTRY
                + "&category=" + lowerCategory
                + "&pageSize=" + PAGE_SIZE
                + "&apiKey=" + NEWS_API_KEY;

        HttpURLConnection connection = null;
        try {
            URL url = new URL(urlString);
            connection = (HttpURLConnection) url.openConnection();

            // ── Request configuration ──────────────────────────────────────
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(CONNECT_TIMEOUT_MS);
            connection.setReadTimeout(READ_TIMEOUT_MS);
            connection.setRequestProperty("Accept", "application/json");

            int statusCode = connection.getResponseCode();

            // ── Error status code handling ────────────────────────────────
            switch (statusCode) {
                case HttpURLConnection.HTTP_UNAUTHORIZED: // 401
                    System.err.println("[News] API Error 401: Invalid API Key. "
                            + "Please check NEWS_API_KEY in NewsService.java.");
                    return null;

                case 429: // Too Many Requests (not a constant in HttpURLConnection)
                    System.err.println("[News] API Error 429: Rate limit exceeded. "
                            + "You have hit the free-tier request quota. "
                            + "Please wait before retrying.");
                    return null;

                case HttpURLConnection.HTTP_OK: // 200 — fall through to parsing
                    break;

                default:
                    System.err.println("[News] Unexpected HTTP status: " + statusCode);
                    return null;
            }

            // ── Read response body ────────────────────────────────────────
            StringBuilder responseBody = new StringBuilder();
            // try-with-resources ensures the stream is closed even if parsing fails
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(connection.getInputStream()))) {

                String line;
                while ((line = reader.readLine()) != null) {
                    responseBody.append(line);
                }
            }

            NewsResponse response = gson.fromJson(responseBody.toString(), NewsResponse.class);

            if (!response.isSuccess()) {
                System.err.println("[News] NewsAPI returned non-OK status in body "
                        + "for category '" + category + "'.");
                return null;
            }
            return response;

        } catch (IOException e) {
            System.err.println("[News] Network error while fetching category '"
                    + category + "': " + e.getMessage());
            return null;
        } finally {
    
            if (connection != null) {
                connection.disconnect();
            }
        }
    }
}
