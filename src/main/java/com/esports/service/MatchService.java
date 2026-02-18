package com.esports.service;

import com.esports.model.*;
import com.esports.repository.*;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;

@Service
public class MatchService {

    private final MatchRepository matchRepository;
    private final TournamentRepository tournamentRepository;
    private final PlayerService playerService;
    private final NotificationService notificationService;

    // Corrected Constructor: Only one constructor is needed for all dependencies
    public MatchService(MatchRepository matchRepository,
                        TournamentRepository tournamentRepository,
                        PlayerService playerService,
                        NotificationService notificationService) {
        this.matchRepository = matchRepository;
        this.tournamentRepository = tournamentRepository;
        this.playerService = playerService;
        this.notificationService = notificationService;
    }

    /**
     * Logic for generating matches within a specific bracket.
     * Fixed: Used 'matchRepository' instead of 'matchRepo' to match the field name.
     */
    public void generateMatchesForBracket(Tournament t, Bracket b, List<Team> teams) {
        // Simple Automated Pair Generation
        for (int i = 0; i < teams.size() - 1; i += 2) {
            Match m = new Match();
            m.setTeamA(teams.get(i).getName());
            m.setTeamB(teams.get(i + 1).getName());
            m.setStatus("Upcoming");

            // Save the match and add the ID to the bracket's list
            Match savedMatch = matchRepository.save(m);
            b.getMatchIds().add(savedMatch.getId());
        }
    }

    /**
     * Processes match scores and awards points.
     * Integrated with Notification Module for real-time result updates.
     */
    public void updateMatchScoreAndRankings(String matchId, int scoreA, int scoreB) {
        Match match = matchRepository.findById(matchId).orElse(null);
        if (match == null || "Completed".equals(match.getStatus())) return;

        // 1. Update match scores and status
        match.setTeamAScore(scoreA);
        match.setTeamBScore(scoreB);
        match.setStatus("Completed");
        matchRepository.save(match);

        // 2. Determine the winning team name
        String winningTeamName = (scoreA > scoreB) ? match.getTeamA() : match.getTeamB();

        // 3. Award points to players belonging to the winning team
        List<Player> allPlayers = playerService.getAllPlayers();
        for (Player player : allPlayers) {
            // Check if player's team matches the winning team
            if (player.getTeam() != null && player.getTeam().getName().equals(winningTeamName)) {
                player.setPoints(player.getPoints() + 10);
                playerService.updatePlayer(player);

                // Send result update notification to individual players
                notificationService.sendResultUpdate(
                        player.getEmail(),
                        winningTeamName,
                        (scoreA > scoreB ? scoreA : scoreB)
                );
            }
        }
    }
}