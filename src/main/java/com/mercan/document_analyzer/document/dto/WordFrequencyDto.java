package com.mercan.document_analyzer.document.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Word and its frequency count")
public class WordFrequencyDto {

    @Schema(description = "Word", example = "contract")
    private String word;

    @Schema(description = "Number of occurrences", example = "15")
    private Long count;
}