package com.esports.controller;

import com.esports.model.Team;
import com.esports.service.TeamService;
import com.esports.service.PlayerService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class TeamController {

    private final TeamService teamService;
    private final PlayerService playerService;

    public TeamController(TeamService teamService, PlayerService playerService) {
        this.teamService = teamService;
        this.playerService = playerService;
    }

    @GetMapping("/teams")
    public String teamDashboard(Model model) {
        model.addAttribute("teams", teamService.getAllTeams());
        model.addAttribute("playerService", playerService);
        return "team-dashboard";
    }

    // Modal Add Team logic
    @PostMapping("/add-team")
    public String addTeam(@ModelAttribute Team team) {
        team.setWins(0);
        team.setLosses(0);
        teamService.save(team);
        return "redirect:/teams";
    }

    // Management page save logic
    @PostMapping("/teams/save")
    public String saveTeam(@ModelAttribute Team team) {
        if (team.getWins() < 0) team.setWins(0);
        if (team.getLosses() < 0) team.setLosses(0);
        teamService.save(team);
        return "redirect:/teams";
    }

    @GetMapping("/teams/edit/{id}")
    public String editTeamForm(@PathVariable String id, Model model) {
        if (id == null || id.isEmpty() || id.equals("null")) return "redirect:/teams";

        Team team = teamService.getTeamById(id);
        if (team == null) return "redirect:/teams";

        // This attribute name MUST match the th:object in your HTML
        model.addAttribute("team", team);
        return "edit-team";
    }

    @PostMapping("/teams/update")
    public String updateTeam(@ModelAttribute Team team) {
        teamService.save(team);
        return "redirect:/teams";
    }

    @GetMapping("/teams/delete/{id}")
    public String deleteTeam(@PathVariable String id) {
        if (id != null && !id.isEmpty() && !id.equals("null")) {
            teamService.deleteTeamAndPlayers(id);
        }
        return "redirect:/teams";
    }
}