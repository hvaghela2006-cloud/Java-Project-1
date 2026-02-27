package com.newsaggregator.model;


public class User {

    private int    id;
    private String username;
    private String passwordHash; 
    private String email;

    public User() {}

    /**
     * Convenience constructor used when loading a user from the database.
     *
     * @param id           primary-key ID
     * @param username     unique login name
     * @param passwordHash SHA-256 hex digest of the user's password
     * @param email        unique e-mail address
     */
    public User(int id, String username, String passwordHash, String email) {
        this.id           = id;
        this.username     = username;
        this.passwordHash = passwordHash;
        this.email        = email;
    }

    public int    getId()           { return id;           }
    public String getUsername()     { return username;     }
    public String getPasswordHash() { return passwordHash; }
    public String getEmail()        { return email;        }

    public void setId(int id)                       { this.id           = id;           }
    public void setUsername(String username)        { this.username     = username;     }
    public void setPasswordHash(String passwordHash){ this.passwordHash = passwordHash; }
    public void setEmail(String email)              { this.email        = email;        }

    @Override
    public String toString() {
        return "User{id=" + id + ", username='" + username + "', email='" + email + "'}";
    }
}
