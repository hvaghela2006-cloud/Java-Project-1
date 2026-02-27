package com.newsaggregator.model;

import com.google.gson.annotations.SerializedName;
import java.util.List;


public class NewsResponse {

    
    @SerializedName("status")
    private String status;

    @SerializedName("totalResults")
    private int totalResults;

    @SerializedName("articles")
    private List<NewsArticle> articles;

    public String           getStatus()       { return status;       }
    public int              getTotalResults() { return totalResults; }
    public List<NewsArticle> getArticles()     { return articles;     }

    /** @return true only when the API signalled success and the list is non-null. */
    public boolean isSuccess() {
        return "ok".equalsIgnoreCase(status) && articles != null;
    }
}
