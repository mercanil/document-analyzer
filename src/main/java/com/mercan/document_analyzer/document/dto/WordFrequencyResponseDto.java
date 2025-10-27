package com.mercan.document_analyzer.document.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Response containing word frequency analysis for a document")
public class WordFrequencyResponseDto {

    @Schema(description = "Document ID", example = "1")
    private Long documentId;

    @Schema(description = "Document name", example = "contract.txt")
    private String documentName;

    @Schema(description = "List of words with their frequencies, ordered by frequency descending")
    private List<WordFrequencyDto> frequencies;


}