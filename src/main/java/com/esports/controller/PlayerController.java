package com.esports.controller;

import com.esports.model.Player;
import com.esports.model.Team;
import com.esports.service.PlayerService;
import com.esports.service.TeamService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/players")
public class PlayerController {

    private final PlayerService playerService;
    private final TeamService teamService;

    public PlayerController(PlayerService playerService, TeamService teamService) {
        this.playerService = playerService;
        this.teamService = teamService;
    }

    // SHOW EDIT PLAYER PAGE
    @GetMapping("/edit/{id}")
    public String editPlayer(@PathVariable String id, Model model) {
        Player player = playerService.getPlayerById(id);
        model.addAttribute("player", player);
        model.addAttribute("teams", teamService.getAllTeams());
        return "edit-player";
    }

    // UPDATE PLAYER
    @PostMapping("/dashboard/edit-player") // Use your actual mapping name here
    public String updatePlayer(@ModelAttribute Player formPlayer) {
        // 1. Load the existing data from MongoDB first
        Player existingPlayer = playerService.getPlayerById(formPlayer.getId());

        if (existingPlayer != null) {
            // 2. ONLY update the fields present in your edit form
            existingPlayer.setName(formPlayer.getName());
            existingPlayer.setTeam(formPlayer.getTeam());
            existingPlayer.setAge(formPlayer.getAge());
            existingPlayer.setPoints(formPlayer.getPoints());

            // 3. Save the existing object (this keeps the Email & Password safe!)
            playerService.savePlayer(existingPlayer);
        }
        return "redirect:/dashboard";
    }

    // DELETE PLAYER
    @GetMapping("/delete/{id}")
    public String deletePlayer(@PathVariable String id) {
        playerService.deletePlayer(id);
        return "redirect:/dashboard";
    }

    @PostMapping("/player/save")
    public String savePlayerUpdate(@RequestParam String id, @RequestParam int points) {
        // This calls the logic we added to PlayerService to keep email/password safe
        playerService.updatePlayerPoints(id, points);
        return "redirect:/dashboard";
    }
}
