package com.esports.controller;

import java.util.List;
import com.esports.model.Player;
import com.esports.model.Team;
import com.esports.service.PlayerService;
import com.esports.service.TeamService;
import com.esports.service.NotificationService; // Required for notification module
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/dashboard")
public class DashboardController {

    private final PlayerService playerService;
    private final TeamService teamService;
    private final NotificationService notificationService; // Added to resolve "cannot find symbol"

    // Updated constructor to include NotificationService for dependency injection
    public DashboardController(PlayerService playerService,
                               TeamService teamService,
                               NotificationService notificationService) {
        this.playerService = playerService;
        this.teamService = teamService;
        this.notificationService = notificationService;
    }

    // 1. MAIN PLAYER DASHBOARD VIEW
    @GetMapping
    public String dashboard(Model model) {
        try {
            List<Player> players = playerService.getAllPlayers();
            model.addAttribute("players", players);
            model.addAttribute("totalPlayers", players.size());
            return "dashboard";
        } catch (Exception e) {
            e.printStackTrace();
            return "error";
        }
    }

    // 2. ADD PLAYER FORM
    @GetMapping("/add-player")
    public String addPlayerForm(Model model) {
        model.addAttribute("player", new Player());
        model.addAttribute("teams", teamService.getAllTeams());
        return "add-player";
    }

    // 3. SAVE NEW PLAYER
    @PostMapping("/save-player")
    public String savePlayer(@ModelAttribute Player player, @RequestParam("teamId") String teamId) {
        Team team = teamService.getTeamById(teamId);
        player.setTeam(team);

        // This requires savePlayer(player) to exist in PlayerService.java
        playerService.savePlayer(player);

        // 2. Trigger the real email notification
        notificationService.sendRegistrationConfirm(player.getEmail(), player.getName());

        return "redirect:/dashboard";
    }

    // 4. EDIT PLAYER FORM
    @GetMapping("/edit-player/{id}")
    public String editPlayer(@PathVariable String id, Model model) {
        model.addAttribute("player", playerService.getPlayerById(id));
        model.addAttribute("teams", teamService.getAllTeams());
        return "edit-player";
    }

    // 5. UPDATE PLAYER
    @PostMapping("/update-player")
    public String updatePlayer(@ModelAttribute Player player, @RequestParam("teamId") String teamId) {
        Team team = teamService.getTeamById(teamId);
        player.setTeam(team);
        playerService.updatePlayer(player);
        return "redirect:/dashboard";
    }

    // 6. DELETE PLAYER
    @GetMapping("/delete-player/{id}")
    public String deletePlayer(@PathVariable String id) {
        playerService.deletePlayer(id);
        return "redirect:/dashboard";
    }
}