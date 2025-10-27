package com.mercan.document_analyzer.document.controller;


import com.mercan.document_analyzer.document.service.DocumentAnalysisService;
import com.mercan.document_analyzer.document.dto.SynonymSuggestionResponseDto;
import com.mercan.document_analyzer.document.dto.WordFrequencyResponseDto;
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
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/documents")
@RequiredArgsConstructor
@Slf4j
@Validated
@Tag(name = "Documents", description = "Document management and analysis endpoints")
public class DocumentController {

    private final DocumentAnalysisService documentAnalysisService;

    @GetMapping("/{documentId}/word-frequency")
    @Operation(
            summary = "Get word frequency analysis",
            description = "Returns the top N most frequent words in a document, excluding common words"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Successfully retrieved word frequency",
                    content = @Content(schema = @Schema(implementation = WordFrequencyResponseDto.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Document not found"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid parameters or document has no content"
            )
    })
    public ResponseEntity<WordFrequencyResponseDto> getWordFrequency(
            @Parameter(description = "Document ID", required = true)
            @PathVariable Long documentId,
            @Parameter(description = "Number of top words to return", example = "10")
            @RequestParam(defaultValue = "10") Integer limit) {

        log.info("Received request for word frequency analysis of document {} with limit {}",
                documentId, limit);

        WordFrequencyResponseDto response = documentAnalysisService.analyzeWordFrequency(documentId, limit);

        log.info("Completed word frequency analysis for document {}, found {} unique words",
                documentId, response.getFrequencies().size());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{documentId}/synonyms")
    @Operation(
            summary = "Get AI-powered synonym suggestions",
            description = "Uses Google Gemini AI to suggest synonyms for the longest word in the document. " +
                    "This endpoint leverages Spring AI with Gemini to provide intelligent word alternatives."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Successfully retrieved synonym suggestions",
                    content = @Content(schema = @Schema(implementation = SynonymSuggestionResponseDto.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Document not found"
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "AI service unavailable or error"
            )
    })
    public ResponseEntity<SynonymSuggestionResponseDto> getSynonymSuggestions(
            @Parameter(description = "Document ID", example = "1")
            @PathVariable Long documentId) {

        log.info("Received request for AI synonym suggestions for document {}", documentId);

        SynonymSuggestionResponseDto response = documentAnalysisService.getSynonymSuggestions(documentId);

        log.info("AI generated {} synonyms for word '{}' in document {}",
                response.getSynonyms().size(), response.getLongestWord(), documentId);
        return ResponseEntity.ok(response);
    }
}
