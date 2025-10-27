package com.mercan.document_analyzer.analytics.contoller;


import com.mercan.document_analyzer.analytics.service.AnalyticsService;
import com.mercan.document_analyzer.analytics.dto.InactiveUsersResponseDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/v1/analytics")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Analytics", description = "Analytics and reporting endpoints for user activity")
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    @GetMapping("/inactive-users")
    @Operation(
            summary = "Get count of inactive users",
            description = "Returns the number of users who were registered before the end date " +
                    "and did not upload any documents within the specified time period"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Successfully retrieved inactive users count",
                    content = @Content(schema = @Schema(implementation = InactiveUsersResponseDto.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid date range provided"
            )
    })
    public ResponseEntity<InactiveUsersResponseDto> getInactiveUsers(
            @Parameter(description = "Start date of the period", example = "2024-06-01")
            @RequestParam LocalDate startDate,
            @Parameter(description = "End date of the period", example = "2024-07-01")
            @RequestParam LocalDate endDate) {

        log.info("Received request to get inactive users between {} and {}", startDate, endDate);

        InactiveUsersResponseDto response = analyticsService.getInactiveUsersCount(startDate, endDate);

        log.info("Found {} inactive users", response.getCount());
        return ResponseEntity.ok(response);
    }
}
