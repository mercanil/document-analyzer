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
@Schema(description = "Response containing synonym suggestions for the longest word in a document")
public class SynonymSuggestionResponseDto {

    @Schema(description = "Document ID", example = "1")
    private Long documentId;

    @Schema(description = "Document name", example = "contract.txt")
    private String documentName;

    @Schema(description = "The longest word found in the document", example = "administration")
    private String longestWord;

    @Schema(description = "List of suggested synonyms from AI", example = "[\"management\", \"governance\", \"supervision\"]")
    private List<String> synonyms;

    @Schema(description = "AI model used for generating synonyms", example = "gemini-pro")
    private String aiModel;
}