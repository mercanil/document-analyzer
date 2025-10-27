package com.mercan.document_analyzer.user.repository;

import com.mercan.document_analyzer.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    @Query("""
            SELECT COUNT(DISTINCT u.id)
            FROM User u
            WHERE u.createdAt < :registrationCutoff
            AND NOT EXISTS (
                SELECT 1
                FROM Document d
                WHERE d.user=u
                AND d.uploadedAt >= :startDate
                AND d.uploadedAt <= :endDate
            )
            """)
    Long countInactiveUsers(
            @Param("registrationCutoff") LocalDateTime registrationCutoff,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate
    );
}
