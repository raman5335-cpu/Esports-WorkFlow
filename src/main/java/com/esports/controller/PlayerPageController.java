package com.esports.controller;

import com.esports.model.Player;
import com.esports.service.TeamService;   // ✅ ADD THIS
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/players")
public class PlayerPageController {

    @Autowired
    private TeamService teamService;

    @GetMapping("/add-player")
    public String showAddPlayerForm(Model model) {
        model.addAttribute("player", new Player());
        model.addAttribute("teams", teamService.getAllTeams());
        return "add-player";
    }
}
