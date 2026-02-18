package com.esports.repository;

import com.esports.model.Team;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface TeamRepository extends MongoRepository<Team, String> {
    Team findByEmail(String email);


    // This is the "Magic Fix". It looks for the name anywhere in the string, case-insensitive.
    @Query("{ 'name': { $regex: '^\\\\s*?0\\\\s*$', $options: 'i' } }")
    Team findByNameSafe(String name);
}