package com.esports.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "players")
public class Player {

    @Id
    private String id;

    private String password;
    private String role = "PLAYER"; // Default role

    private String name;
    private String email; // REQUIRED: For sending notifications

    @DBRef
    private Team team;

    private int age;
    // In com.esports.model.Player.java
    private int points = 0; // Initialize with 0 to prevent null errors

    public Player() {}

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Team getTeam() { return team; }
    public void setTeam(Team team) { this.team = team; }

    public int getAge() { return age; }
    public void setAge(int age) { this.age = age; }

    public int getPoints() { return points; }
    public void setPoints(int points) { this.points = points; }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
    // Add these to your Player.java
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
}
