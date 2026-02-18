package com.esports.controller;

import com.esports.model.*;
import com.esports.service.*;
import com.esports.repository.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/tournaments")
public class TournamentController {

    private final TournamentRepository tournamentRepo;
    private final TeamService teamService;
    private final MatchRepository matchRepo;

    public TournamentController(TournamentRepository tournamentRepo, TeamService teamService, MatchRepository matchRepo) {
        this.tournamentRepo = tournamentRepo;
        this.teamService = teamService;
        this.matchRepo = matchRepo;
    }

    @GetMapping
    public String listTournaments(Model model) {
        model.addAttribute("tournaments", tournamentRepo.findAll());
        model.addAttribute("allTeams", teamService.getAllTeams());
        model.addAttribute("tournament", new Tournament());
        return "tournaments";
    }

    @PostMapping("/create")
    public String createTournament(@RequestParam String name, @RequestParam String format, @RequestParam List<String> teamIds) {
        Tournament tournament = new Tournament();
        tournament.setName(name);
        tournament.setFormat(format);
        tournament.setStatus("Upcoming");
        tournament.setRegisteredTeamIds(teamIds);

        List<Bracket> brackets = new ArrayList<>();
        Bracket mainBracket = new Bracket();
        mainBracket.setId(UUID.randomUUID().toString());
        mainBracket.setName("Initial Round");
        mainBracket.setMatchIds(new ArrayList<>());
        brackets.add(mainBracket);
        tournament.setBrackets(brackets);

        tournamentRepo.save(tournament);
        return "redirect:/tournaments";
    }

    @GetMapping("/manage/{id}")
    public String viewBracket(@PathVariable String id, Model model) {
        Tournament t = tournamentRepo.findById(id).orElse(null);
        if (t != null) {
            List<Team> participantTeams = t.getRegisteredTeamIds().stream()
                    .map(teamService::getTeamById)
                    .collect(Collectors.toList());

            model.addAttribute("tournament", t);
            model.addAttribute("participantTeams", participantTeams);
            model.addAttribute("matchRepo", matchRepo);
            return "tournament-bracket";
        }
        return "redirect:/tournaments";
    }

    @PostMapping("/add-bracket")
    public String addBracket(@RequestParam String tournamentId, @RequestParam String bracketName) {
        Tournament t = tournamentRepo.findById(tournamentId).orElse(null);
        if (t != null) {
            Bracket newBracket = new Bracket();
            newBracket.setId(UUID.randomUUID().toString());
            newBracket.setName(bracketName);
            newBracket.setMatchIds(new ArrayList<>());
            t.getBrackets().add(newBracket);
            tournamentRepo.save(t);
        }
        return "redirect:/tournaments/manage/" + tournamentId;
    }

    @PostMapping("/fix-match-manual")
    public String fixMatchManual(@RequestParam String tournamentId,
                                 @RequestParam String bracketId,
                                 @RequestParam String teamAId,
                                 @RequestParam String teamBId) {
        Tournament tournament = tournamentRepo.findById(tournamentId).orElse(null);
        Team teamA = teamService.getTeamById(teamAId);
        Team teamB = teamService.getTeamById(teamBId);

        if (tournament != null && teamA != null && teamB != null) {
            Match match = new Match();
            match.setTeamAId(teamA.getId());
            match.setTeamBId(teamB.getId());
            match.setTeamA(teamA.getName().trim());
            match.setTeamB(teamB.getName().trim());
            match.setTeamAScore(0);
            match.setTeamBScore(0);
            match.setStatus("Scheduled");
            match.setFinalized(false);
            Match savedMatch = matchRepo.save(match);

            for (Bracket b : tournament.getBrackets()) {
                if (b.getId().equals(bracketId)) {
                    if (b.getMatchIds() == null) b.setMatchIds(new ArrayList<>());
                    b.getMatchIds().add(savedMatch.getId());
                    break;
                }
            }
            tournamentRepo.save(tournament);
        }
        return "redirect:/tournaments/manage/" + tournamentId;
    }

    @PostMapping("/update-score")
    public String updateScore(@RequestParam String matchId, @RequestParam int scoreA,
                              @RequestParam int scoreB, @RequestParam String tournamentId) {
        Match m = matchRepo.findById(matchId).orElse(null);
        if (m != null) {
            m.setTeamAScore(scoreA);
            m.setTeamBScore(scoreB);
            matchRepo.save(m);
        }
        return "redirect:/tournaments/manage/" + tournamentId;
    }

    @PostMapping("/finalize-match")
    public String finalizeMatch(@RequestParam String matchId,
                                @RequestParam String tournamentId,
                                @RequestParam int scoreA,
                                @RequestParam int scoreB) {
        Match m = matchRepo.findById(matchId).orElse(null);

        if (m == null || m.isFinalized()) {
            return "redirect:/tournaments/manage/" + tournamentId;
        }

        m.setTeamAScore(scoreA);
        m.setTeamBScore(scoreB);

        Team teamA = teamService.getTeamById(m.getTeamAId());
        Team teamB = teamService.getTeamById(m.getTeamBId());

        if (teamA != null && teamB != null) {
            if (scoreA > scoreB) {
                teamA.setWins(teamA.getWins() + 1);
                teamB.setLosses(teamB.getLosses() + 1);
            } else if (scoreB > scoreA) {
                teamB.setWins(teamB.getWins() + 1);
                teamA.setLosses(teamA.getLosses() + 1);
            }
            teamService.saveTeam(teamA);
            teamService.saveTeam(teamB);
            m.setFinalized(true);
            m.setStatus("Completed");
            matchRepo.save(m);
        }
        return "redirect:/tournaments/manage/" + tournamentId;
    }
}