package com.esports.model;

import lombok.Data;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Data
public class Bracket {
    private String id;
    private String name;
    private List<String> matchIds = new ArrayList<>();

    // Constructor to ensure ID is never null
    public Bracket() {
        this.id = UUID.randomUUID().toString();
    }
}