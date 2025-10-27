package com.mercan.document_analyzer.data;


import com.mercan.document_analyzer.team.entity.Team;

import java.time.LocalDateTime;

public class TeamBuilder {
    private String name = "Test Team";
    private final LocalDateTime createdAt = LocalDateTime.now();
    private final LocalDateTime updatedAt = LocalDateTime.now();

    private TeamBuilder() {}

    public static TeamBuilder aTeam() {
        return new TeamBuilder();
    }


    public TeamBuilder withName(String name) {
        this.name = name;
        return this;
    }

    public Team build() {
        Team team = new Team();
        team.setName(name);
        team.setCreatedAt(createdAt);
        team.setUpdatedAt(updatedAt);
        return team;
    }
}