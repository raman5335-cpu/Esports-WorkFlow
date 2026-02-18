package com.esports.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDateTime;

@Document(collection = "matches")
public class Match {
    @Id
    private String id;
    private String tournamentId;
    private String teamAId;
    private String teamBId;
    private String teamA;
    private String teamB;
    private int teamAScore = 0; // Initialize to 0
    private int teamBScore = 0; // Initialize to 0
    private String status = "Scheduled";
    private LocalDateTime matchTime;
    private boolean isFinalized = false;

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getTournamentId() { return tournamentId; }
    public void setTournamentId(String tournamentId) { this.tournamentId = tournamentId; }
    public String getTeamAId() { return teamAId; }
    public void setTeamAId(String teamAId) { this.teamAId = teamAId; }
    public String getTeamBId() { return teamBId; }
    public void setTeamBId(String teamBId) { this.teamBId = teamBId; }
    public String getTeamA() { return teamA; }
    public void setTeamA(String teamA) { this.teamA = teamA; }
    public String getTeamB() { return teamB; }
    public void setTeamB(String teamB) { this.teamB = teamB; }
    public int getTeamAScore() { return teamAScore; }
    public void setTeamAScore(int teamAScore) { this.teamAScore = teamAScore; }
    public int getTeamBScore() { return teamBScore; }
    public void setTeamBScore(int teamBScore) { this.teamBScore = teamBScore; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDateTime getMatchTime() { return matchTime; }
    public void setMatchTime(LocalDateTime matchTime) { this.matchTime = matchTime; }
    public boolean isFinalized() { return isFinalized; }
    public void setFinalized(boolean finalized) { isFinalized = finalized; }
}