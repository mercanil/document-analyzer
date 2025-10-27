package com.mercan.document_analyzer.team.repository;

import com.mercan.document_analyzer.team.entity.Team;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TeamRepository extends JpaRepository<Team , Long> {
}
