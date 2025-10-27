package com.mercan.document_analyzer.analytics.contoller;


import com.mercan.document_analyzer.analytics.dto.InactiveUsersResponseDto;
import com.mercan.document_analyzer.config.TestcontainersConfiguration;
import com.mercan.document_analyzer.data.DocumentBuilder;
import com.mercan.document_analyzer.data.TeamBuilder;
import com.mercan.document_analyzer.data.UserBuilder;
import com.mercan.document_analyzer.document.entity.Document;
import com.mercan.document_analyzer.document.repository.DocumentRepository;
import com.mercan.document_analyzer.team.entity.Team;
import com.mercan.document_analyzer.team.repository.TeamRepository;
import com.mercan.document_analyzer.user.entity.User;
import com.mercan.document_analyzer.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class AnalyticsControllerIT extends TestcontainersConfiguration {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private DocumentRepository documentRepository;

    @Autowired
    private TeamRepository teamRepository;

    private String baseUrl;
    private Team testTeam;

    @BeforeEach
    void setUp() {
        baseUrl = "http://localhost:" + port + "/api/v1/analytics";

        documentRepository.deleteAll();
        userRepository.deleteAll();
        teamRepository.deleteAll();

        testTeam = TeamBuilder.aTeam()
                .withName("Engineering")
                .build();
        testTeam = teamRepository.save(testTeam);
    }

    @Test
    void shouldHandleActiveUser() {
        LocalDateTime baseTime = LocalDateTime.of(2025, 10, 17, 12, 0);

        User activeUser1 = UserBuilder.aUser()
                .withEmail("active1@example.com")
                .withTeam(testTeam)
                .createdAt(baseTime.minusDays(30))
                .build();
        activeUser1 = userRepository.save(activeUser1);

        Document doc1 = DocumentBuilder.aDocument()
                .withUser(activeUser1)
                .uploadedAt(baseTime)
                .build();
        documentRepository.save(doc1);

        String url = baseUrl + "/inactive-users?startDate=2025-10-27&endDate=2025-11-01";
        ResponseEntity<InactiveUsersResponseDto> response = restTemplate.getForEntity(
                url,
                InactiveUsersResponseDto.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getCount()).isEqualTo(1);
    }

    @Test
    void shouldHandleNoUsers() {

        String url = baseUrl + "/inactive-users?startDate=2024-06-01&endDate=2024-07-01";
        ResponseEntity<InactiveUsersResponseDto> response = restTemplate.getForEntity(
                url,
                InactiveUsersResponseDto.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getCount()).isZero();
    }

    @Test
    void shouldReturn400_whenInvalidDateRange() {
        String url = baseUrl + "/inactive-users?startDate=2024-07-01&endDate=2024-06-01";
        ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void shouldReturn400_whenDateParametersMissing() {
        String url = baseUrl + "/inactive-users?startDate=2024-06-01";
        ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

}