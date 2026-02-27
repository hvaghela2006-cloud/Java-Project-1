package com.newsaggregator.model;

import com.google.gson.annotations.SerializedName;

public class NewsArticle {

    public static class Source {
        @SerializedName("id")
        private String id;

        @SerializedName("name")
        private String name;

        public String getId()   { return id;   }
        public String getName() { return name; }
    }

    @SerializedName("source")
    private Source source;

    @SerializedName("author")
    private String author;

    @SerializedName("title")
    private String title;

    @SerializedName("description")
    private String description;

    @SerializedName("url")
    private String url;

    @SerializedName("publishedAt")
    private String publishedAt;

    
    public Source getSource()      { return source;      }
    public String getAuthor()      { return author;      }
    public String getTitle()       { return title;       }
    public String getDescription() { return description; }
    public String getUrl()         { return url;         }
    public String getPublishedAt() { return publishedAt; }

    @Override
    public String toString() {
        String src = (source != null && source.getName() != null)
                ? source.getName() : "Unknown Source";
        return "[" + src + "] " + title;
    }
}
