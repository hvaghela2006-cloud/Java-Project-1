package com.newsaggregator.engine;

import com.newsaggregator.model.NewsArticle;
import com.newsaggregator.model.NewsResponse;
import com.newsaggregator.model.UserPreference;
import com.newsaggregator.service.DatabaseService;
import com.newsaggregator.service.NewsService;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;


public class PersonalizationEngine {

    private final DatabaseService dbService;
    private final NewsService     newsService;

    /**
     * @param dbService   shared database access layer
     * @param newsService news-fetching service
     */
    public PersonalizationEngine(DatabaseService dbService, NewsService newsService) {
        this.dbService   = dbService;
        this.newsService = newsService;
    }

    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Builds a personalised news feed for the given user.
     *
     * <p>Fetches articles for every category stored in the user's preferences.
     * Categories that fail to return data (network error, API error) are silently
     * skipped so the feed still shows what is available.</p>
     *
     * @param userId the database ID of the currently logged-in user
     * @return combined list of {@link NewsArticle}; empty if no preferences are
     *         saved or no articles could be retrieved
     */
    public List<NewsArticle> getPersonalizedFeed(int userId) {
        // Step 1 — load preferences from MySQL
        List<UserPreference> preferences = dbService.getUserPreferences(userId);

        if (preferences.isEmpty()) {
            System.out.println("[Engine] No preferences found for this user. "
                    + "Please add at least one category first.");
            return Collections.emptyList();
        }

        // Step 2 & 3 — fetch and aggregate
        List<NewsArticle> feed = new ArrayList<>();

        for (UserPreference pref : preferences) {
            String category = pref.getCategory();
            System.out.println("[Engine] Fetching headlines for category: " + category + "...");

            NewsResponse response = newsService.fetchTopHeadlines(category);

            if (response != null && response.isSuccess()) {
                List<NewsArticle> articles = response.getArticles();
                articles.stream()
                        .filter(a -> a.getTitle() != null && !a.getTitle().isBlank()
                                  && !a.getTitle().equalsIgnoreCase("[Removed]"))
                        .forEach(feed::add);

                System.out.println("[Engine] Added " + articles.size()
                        + " articles from category '" + category + "'.");
            } else {
                System.out.println("[Engine] Could not retrieve articles for '"
                        + category + "'. Skipping.");
            }
        }

        return feed;
    }
}
