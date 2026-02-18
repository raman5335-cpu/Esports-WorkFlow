package com.esports.controller;

import com.esports.model.Player;
import com.esports.model.Team;
import com.esports.service.PlayerService;
import com.esports.service.TeamService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Controller
public class LeaderboardController {

    private final TeamService teamService;
    private final PlayerService playerService;

    public LeaderboardController(TeamService teamService, PlayerService playerService) {
        this.teamService = teamService;
        this.playerService = playerService;
    }

    @GetMapping("/leaderboard")
    public String showLeaderboard(Model model) {
        // Team Rankings sorted by Wins
        List<Team> teamRankings = teamService.getAllTeams().stream()
                .sorted(Comparator.comparingInt(Team::getWins).reversed())
                .collect(Collectors.toList());

        // Player Rankings sorted by Points
        List<Player> playerRankings = playerService.getAllPlayers().stream()
                .sorted(Comparator.comparingInt(Player::getPoints).reversed())
                .collect(Collectors.toList());

        model.addAttribute("teamRankings", teamRankings);
        model.addAttribute("playerRankings", playerRankings);
        return "leaderboard";
    }
}