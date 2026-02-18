package com.esports.controller;

import com.esports.model.Player;
import com.esports.model.Team;
import com.esports.service.PlayerService;
import com.esports.service.TeamService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@Controller
public class TeamAuthController {

    @Autowired
    private TeamService teamService;

    @Autowired
    private PlayerService playerService;

    // --- TEAM REGISTRATION ---
    @GetMapping("/team/register")
    public String showTeamRegister(Model model) {
        model.addAttribute("team", new Team());
        return "team-register";
    }

    @PostMapping("/team/register")
    public String handleTeamRegister(@ModelAttribute Team team) {
        teamService.saveTeam(team);
        return "redirect:/team/login?success";
    }

    // --- TEAM LOGIN (BY TEAM NAME) ---
    @GetMapping("/team/login")
    public String showTeamLogin() {
        return "team-login";
    }

    @PostMapping("/team/login")
    public String handleTeamLogin(@RequestParam String name,
                                  @RequestParam String password,
                                  HttpSession session,
                                  Model model) {
        Team team = teamService.getTeamByName(name);

        if (team != null && team.getPassword().equals(password)) {
            session.setAttribute("currentTeam", team);
            return "redirect:/team/captain-portal";
        } else {
            model.addAttribute("error", "Invalid Team Name or Password.");
            return "team-login";
        }
    }

    // --- CAPTAIN PORTAL (DASHBOARD) ---
    @GetMapping("/team/captain-portal")
    public String showCaptainPortal(HttpSession session, Model model) {
        Team team = (Team) session.getAttribute("currentTeam");
        if (team == null) return "redirect:/team/login";

        // 1. Internal Member Ranking
        List<Player> teamMembers = playerService.getAllPlayers().stream()
                .filter(p -> p.getTeam() != null && p.getTeam().getId().equals(team.getId()))
                .sorted((p1, p2) -> Integer.compare(p2.getPoints(), p1.getPoints()))
                .collect(Collectors.toList());

        // 2. Global Team Ranking (Fixed sorting logic)
        List<Team> rankedTeams = teamService.getAllTeams().stream()
                .sorted((t1, t2) -> {
                    // Primary: Sort by Wins
                    int winCompare = Integer.compare(t2.getWins(), t1.getWins());
                    if (winCompare != 0) return winCompare;

                    // Secondary: Manual Win Rate calculation to avoid "symbol not found"
                    double wr1 = (t1.getWins() + t1.getLosses() == 0) ? 0 : (double) t1.getWins() / (t1.getWins() + t1.getLosses());
                    double wr2 = (t2.getWins() + t2.getLosses() == 0) ? 0 : (double) t2.getWins() / (t2.getWins() + t2.getLosses());
                    return Double.compare(wr2, wr1);
                })
                .collect(Collectors.toList());

        // Find rank in the list (index + 1)
        int teamRank = 0;
        for (int i = 0; i < rankedTeams.size(); i++) {
            if (rankedTeams.get(i).getId().equals(team.getId())) {
                teamRank = i + 1;
                break;
            }
        }

        // 3. Free Agents List
        List<Player> freeAgents = playerService.getAllPlayers().stream()
                .filter(p -> p.getTeam() == null)
                .collect(Collectors.toList());

        // 4. Capacity Logic
        int maxCapacity = 5;
        int currentSize = teamMembers.size();
        double rosterPercentage = ((double) currentSize / maxCapacity) * 100;

        model.addAttribute("team", team);
        model.addAttribute("members", teamMembers);
        model.addAttribute("freeAgents", freeAgents);
        model.addAttribute("teamRank", teamRank);
        model.addAttribute("rosterCount", currentSize);
        model.addAttribute("rosterLimit", maxCapacity);
        model.addAttribute("rosterProgress", rosterPercentage);

        return "captain-portal";
    }

    // --- LOGOUT ---
    @GetMapping("/team/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/team/login?logout";
    }
}