package com.mercan.document_analyzer.user.entity;

import com.mercan.document_analyzer.document.entity.Document;
import com.mercan.document_analyzer.common.entity.BaseEntity;
import com.mercan.document_analyzer.team.entity.Team;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class User extends BaseEntity {

    @Column(nullable = false, unique = true)
    private String email;

    @ManyToOne(fetch = FetchType.LAZY,optional = false)
    @JoinColumn(name = "team_id", nullable = false)
    private Team team;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Document> documents;

    public void addDocument(Document document) {
        documents.add(document);
        document.setUser(this);
    }

    public void removeDocument(Document document) {
        documents.remove(document);
        document.setUser(null);
    }
}