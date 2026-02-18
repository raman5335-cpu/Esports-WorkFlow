package com.esports.controller;

import com.esports.model.Player;
import com.esports.service.PlayerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;



@Controller
public class LoginController {

    @Autowired
    private PlayerService playerService;

    @Autowired
    private JavaMailSender mailSender;
    // --- PLAYER AUTHENTICATION ---

    @GetMapping("/player/login")
    public String showPlayerLogin() {
        return "player-login";
    }

    @PostMapping("/player/login")
    public String handlePlayerLogin(@RequestParam String username,
                                    @RequestParam String password,
                                    Model model) {
        Player player = playerService.getPlayerByName(username);

        // FIX: Check if player exists AND if they actually have a password set in DB
        // inside handlePlayerLogin method
        if (player != null && player.getPassword() != null && player.getPassword().equals(password)) {
            return "redirect:/player/profile/" + player.getId();
        } else {
            model.addAttribute("error", "Invalid username or password");
            return "player-login";
        }
    }
    // This is the destination - it MUST match the redirect above
    // --- ONLY ONE INSTANCE OF THIS METHOD SHOULD EXIST ---
    @GetMapping("/player/profile/{id}")
    public String showPlayerProfile(@PathVariable String id, Model model) {
        Player player = playerService.getPlayerById(id);

        // Safety check to prevent crashes if ID is wrong
        if (player == null) {
            return "redirect:/player/login";
        }

        model.addAttribute("player", player);

        // Fetch all players and sort by points for the leaderboard
        List<Player> leaderboard = playerService.getAllPlayers();
        leaderboard.sort((p1, p2) -> Integer.compare(p2.getPoints(), p1.getPoints()));
        model.addAttribute("leaderboard", leaderboard);

        // If player has a team, find their teammates
        if (player.getTeam() != null) {
            List<Player> teammates = playerService.getAllPlayers().stream()
                    .filter(p -> p.getTeam() != null && p.getTeam().getId().equals(player.getTeam().getId()))
                    .filter(p -> !p.getId().equals(player.getId()))
                    .collect(Collectors.toList());
            model.addAttribute("teammates", teammates);
        }
        return "player-profile";
    }

    @GetMapping("/player/register")
    public String showPlayerRegister(Model model) {
        // This line fixes the error!
        // It provides the 'player' object that the HTML form is looking for.
        model.addAttribute("player", new Player());
        return "player-register";
    }

    @PostMapping("/player/register")
    public String handlePlayerRegistration(@ModelAttribute Player player) {
        player.setPoints(0);
        playerService.savePlayer(player);

        try {
            // This fixes the "cannot find symbol: class SimpleMailMessage" error
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom("capstone5335@gmail.com"); // Matches your application.properties
            message.setTo(player.getEmail());
            message.setSubject("Registration Successful!");
            message.setText("Welcome " + player.getName() + " to the E-Sports League!");

            mailSender.send(message);
        } catch (Exception e) {
            System.err.println("Email error: " + e.getMessage());
        }

        return "redirect:/player/login?success";
    }

    // --- ORGANIZER AUTHENTICATION ---

    @GetMapping("/login")
    public String showLogin() {
        return "login";
    }

    @PostMapping("/login")
    public String handleLogin(@RequestParam String username,
                              @RequestParam String password,
                              Model model) {
        // Manual check for Organizer credentials
        if ("organizer".equals(username) && "admin123".equals(password)) {
            return "redirect:/tournaments";
        }
        model.addAttribute("error", "Invalid Organizer Credentials. Try again.");
        return "login";
    }
}