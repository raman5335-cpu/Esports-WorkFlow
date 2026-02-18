package com.esports.controller;

import com.esports.repository.TournamentRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class EsportsAppController {

    private final TournamentRepository tournamentRepo;

    public EsportsAppController(TournamentRepository tournamentRepo) {
        this.tournamentRepo = tournamentRepo;
    }

    @GetMapping("/")
    public String index(Model model) {
        // Redirect to the dashboard as requested
        return "redirect:/dashboard";
    }
}