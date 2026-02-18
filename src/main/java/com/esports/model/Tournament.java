package com.esports.model;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.util.ArrayList;
import java.util.List;

@Data
@Document(collection = "tournaments")
public class Tournament {
    @Id
    private String id;
    private String name;
    private String game;
    private String format;
    private int teamLimit;
    private String status;
    private List<String> registeredTeamIds = new ArrayList<>();

    // NEW: Logic added to support multi-bracket generation
    private List<Bracket> brackets = new ArrayList<>();
}