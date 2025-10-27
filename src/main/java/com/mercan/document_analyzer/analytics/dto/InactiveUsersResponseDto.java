package com.mercan.document_analyzer.analytics.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Response containing count of inactive users")
public class InactiveUsersResponseDto {

    @Schema(description = "Number of users who were registered before end date and did not upload documents in the period", example = "15")
    private Long count;

    @Schema(description = "Start date of the checked period", example = "2024-06-01")
    private LocalDate startDate;

    @Schema(description = "End date of the checked period", example = "2024-07-01")
    private LocalDate endDate;
}