package com.esports.service;

import com.esports.model.Team;
import com.esports.repository.TeamRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class TeamService {

    private final TeamRepository teamRepository;
    private final PlayerService playerService;

    public TeamService(TeamRepository teamRepository, PlayerService playerService) {
        this.teamRepository = teamRepository;
        this.playerService = playerService;
    }

    public void save(Team team) {
        teamRepository.save(team);
    }

    public Team getTeamByName(String name) {
        if (name == null || name.trim().isEmpty()) return null;
        // Uses the regex search to bypass hidden character issues
        return teamRepository.findByNameSafe(name.trim());
    }

    public Team login(String email, String password) {
        Team team = teamRepository.findByEmail(email); // Assuming this returns a Team object

        if (team != null && team.getPassword().equals(password)) {
            return team;
        }
        return null;
    }
    public void saveTeam(Team team) {
        if (team != null) {
            teamRepository.save(team); // This must be the MongoRepository save method
            System.out.println("Stats saved for Team: " + team.getName() +
                    " | Wins: " + team.getWins());
        }
    }
    public void deleteTeamAndPlayers(String teamId) {
        Team team = getTeamById(teamId);
        if (team != null) {
            playerService.deletePlayersByTeam(team);
            teamRepository.deleteById(teamId);
        }
    }

    public Team getTeamByEmail(String email) {
        return teamRepository.findByEmail(email);
    }

    public List<Team> getAllTeams() {
        return teamRepository.findAll();
    }

    public Team getTeamById(String id) {
        return teamRepository.findById(id).orElse(null);
    }
}