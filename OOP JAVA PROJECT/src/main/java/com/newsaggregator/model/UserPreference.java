package com.newsaggregator.model;


public class UserPreference {

    private int    id;
    private int    userId;
    private String category;

   
    public UserPreference() {}

    /**
     * @param id       
     * @param userId   
     * @param category 
     */
    public UserPreference(int id, int userId, String category) {
        this.id       = id;
        this.userId   = userId;
        this.category = category;
    }


    public int    getId()       { return id;       }
    public int    getUserId()   { return userId;   }
    public String getCategory() { return category; }

    public void setId(int id)             { this.id       = id;       }
    public void setUserId(int userId)     { this.userId   = userId;   }
    public void setCategory(String cat)   { this.category = cat;      }

    @Override
    public String toString() {
        return "UserPreference{id=" + id + ", userId=" + userId
                + ", category='" + category + "'}";
    }
}
