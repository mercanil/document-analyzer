package com.mercan.document_analyzer.data;



import com.mercan.document_analyzer.team.entity.Team;
import com.mercan.document_analyzer.user.entity.User;

import java.time.LocalDateTime;

public class UserBuilder {
    private String email = "test@example.com";
    private Team team;
    private LocalDateTime createdAt = LocalDateTime.now().minusDays(30);
    private final LocalDateTime updatedAt = LocalDateTime.now();

    private UserBuilder() {}

    public static UserBuilder aUser() {
        return new UserBuilder();
    }


    public UserBuilder withEmail(String email) {
        this.email = email;
        return this;
    }

    public UserBuilder withTeam(Team team) {
        this.team = team;
        return this;
    }

    public UserBuilder createdAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
        return this;
    }


    public User build() {
        User user = new User();
        user.setEmail(email);
        user.setTeam(team);
        user.setCreatedAt(createdAt);
        user.setUpdatedAt(updatedAt);
        return user;
    }
}