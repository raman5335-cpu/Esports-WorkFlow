package com.esports.service;

import com.esports.model.Player;
import com.esports.model.Team;
import com.esports.repository.PlayerRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PlayerService {

    private final PlayerRepository playerRepository;

    public PlayerService(PlayerRepository playerRepository) {
        this.playerRepository = playerRepository;
    }

    public Player addPlayer(Player player) {
        return playerRepository.save(player);
    }

    public Player updatePlayer(Player updatedData) {
        // 1. Find the player currently in the database
        Player existingPlayer = playerRepository.findById(updatedData.getId()).orElse(null);

        if (existingPlayer != null) {
            // 2. Map only the fields you want to change from the Dashboard form
            existingPlayer.setName(updatedData.getName());
            existingPlayer.setTeam(updatedData.getTeam());
            existingPlayer.setAge(updatedData.getAge());
            existingPlayer.setPoints(updatedData.getPoints());

            // 3. Save the existing object.
            // Crucially, we NEVER call setPassword(null) or setEmail(null) here.
            return playerRepository.save(existingPlayer);
        }
        return null;
    }
    public List<Player> getAllPlayers() {
        return playerRepository.findAll();
    }

    public Player getPlayerById(String id) {
        return playerRepository.findById(id).orElse(null);
    }

    public void deletePlayer(String id) {
        playerRepository.deleteById(id);
    }

    public void savePlayer(Player player) {
        playerRepository.save(player);
    }

    public void deletePlayersByTeam(Team team) {
        playerRepository.deleteByTeam(team);
    }

    public long countPlayersByTeam(Team team) {
        return playerRepository.countByTeam(team);
    }

    public Player getPlayerByEmail(String email) {
        return playerRepository.findByEmail(email); // Requires findByEmail in PlayerRepository
    }

    public Player getPlayerByName(String name) {
        return playerRepository.findByName(name).orElse(null);
    }

    public void updatePlayerPoints(String id, int newPoints) {
        // 1. Fetch the FULL existing record from MongoDB
        Player existingPlayer = playerRepository.findById(id).orElse(null);

        if (existingPlayer != null) {
            // 2. Update ONLY the points field
            existingPlayer.setPoints(newPoints);

            // 3. Save the full object back.
            // Because 'existingPlayer' still has the email and password,
            // those fields will NOT be deleted in MongoDB.
            playerRepository.save(existingPlayer);
        }
    }



}
