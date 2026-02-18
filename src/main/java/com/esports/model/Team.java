package com.esports.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "teams")
public class Team {

    @Id
    private String id;

    private String name;
    private String captain;
    // Inside Team.java
    private int wins = 0;
    private int losses = 0;

    private String password;
    private String email;
    private String role = "TEAM_CAPTAIN"; // Role for team management

    // Standard Getters and Setters for these fields...
    public Team() {}

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCaptain() { return captain; }
    public void setCaptain(String captain) { this.captain = captain; }

    public int getWins() { return wins; }
    public void setWins(int wins) { this.wins = wins; }

    public int getLosses() { return losses; }
    public void setLosses(int losses) { this.losses = losses; }

    // Add these to your Team.java
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public double getWinRate() {
        int totalGames = this.wins + this.losses;
        if (totalGames == 0) return 0.0;
        // Calculates percentage (e.g., 75.0)
        return ((double) this.wins / totalGames) * 100;
    }
}
