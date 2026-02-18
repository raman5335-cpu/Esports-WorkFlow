package com.esports.service;

import com.esports.model.Tournament;
import com.esports.repository.TournamentRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class TournamentService {

    private final TournamentRepository tournamentRepository;

    public TournamentService(TournamentRepository tournamentRepository) {
        this.tournamentRepository = tournamentRepository;
    }

    public List<Tournament> getAllTournaments() {
        return tournamentRepository.findAll();
    }

    public Tournament getTournamentById(String id) {
        return tournamentRepository.findById(id).orElse(null);
    }

    public void saveTournament(Tournament tournament) {
        tournamentRepository.save(tournament);
    }
}