package com.esports.repository;

import com.esports.model.Player;
import com.esports.model.Team;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface PlayerRepository extends MongoRepository<Player, String> {

    // Fix for login error (added previously)
    Player findByEmail(String email);

    // FIX for deleteByTeam error
    void deleteByTeam(Team team);

    // FIX for countByTeam error
    long countByTeam(Team team);
    Optional<Player> findByName(String name);

}