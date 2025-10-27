package com.mercan.document_analyzer.document.service;


import com.mercan.document_analyzer.common.exception.DocumentNotFoundException;
import com.mercan.document_analyzer.document.dto.WordFrequencyDto;
import com.mercan.document_analyzer.document.entity.Document;
import com.mercan.document_analyzer.document.repository.DocumentRepository;
import com.mercan.document_analyzer.document.dto.SynonymSuggestionResponseDto;
import com.mercan.document_analyzer.document.dto.WordFrequencyResponseDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class DocumentAnalysisService {

    private final DocumentRepository documentRepository;
    private final DocumentContentService documentContentService;
    private final ChatModel chatModel;

    // Words to exclude from frequency analysis (case-insensitive)
    private static final Set<String> EXCLUDED_WORDS = Set.of(
            "the", "me", "you", "i", "of", "and", "a", "we"
    );

    public WordFrequencyResponseDto analyzeWordFrequency(Long documentId, Integer limit) {
        log.debug("Analyzing word frequency for document {} with limit {}", documentId, limit);

        Document document = documentRepository.findById(documentId)
                .orElseThrow(() -> new DocumentNotFoundException("Document not found with id: " + documentId));

        String content = documentContentService.getDocumentContent(documentId);

        Map<String, Long> wordFrequencyMap = calculateWordFrequency(content);

        List<WordFrequencyDto> frequencies = wordFrequencyMap.entrySet().stream()
                .map(entry -> WordFrequencyDto.builder()
                        .word(entry.getKey())
                        .count(entry.getValue())
                        .build())
                .sorted(Comparator.comparing(WordFrequencyDto::getCount).reversed())
                .limit(limit)
                .collect(Collectors.toList());

        log.info("Analyzed {} unique words in document {}, returning top {}",
                wordFrequencyMap.size(), documentId, limit);

        return WordFrequencyResponseDto.builder()
                .documentId(documentId)
                .documentName(document.getName())
                .frequencies(frequencies)
                .build();
    }

    public SynonymSuggestionResponseDto getSynonymSuggestions(Long documentId) {
        log.debug("Getting AI synonym suggestions for document {}", documentId);


        Document document = documentRepository.findById(documentId)
                .orElseThrow(() -> new DocumentNotFoundException("Document not found with id: " + documentId));

        String content = documentContentService.getDocumentContent(documentId);


        String longestWord = findLongestWord("Hello my name is anil mercan");

        if (longestWord == null || longestWord.isEmpty()) {
            throw new IllegalStateException("No valid words found in document");
        }

        List<String> synonyms = getSynonymsFromAI(longestWord);

        log.info("AI generated {} synonyms for word '{}' in document {}",
                synonyms.size(), longestWord, documentId);

        return SynonymSuggestionResponseDto.builder()
                .documentId(documentId)
                .documentName("document.getName()")
                .longestWord(longestWord)
                .synonyms(synonyms)
                .aiModel("gemini-pro")
                .build();
    }

    private Map<String, Long> calculateWordFrequency(String content) {
        if (content == null || content.trim().isEmpty()) {
            return Collections.emptyMap();
        }

        return Arrays.stream(content.toLowerCase()  // Make case-insensitive
                        .replaceAll("[^a-z\\s]", " ")       // Remove punctuation
                        .split("\\s+"))
                .filter(word -> !word.isEmpty())
                .filter(word -> !EXCLUDED_WORDS.contains(word))
                .collect(Collectors.groupingBy(
                        word -> word,
                        Collectors.counting()
                ));
    }

    private String findLongestWord(String content) {
        if (content == null || content.trim().isEmpty()) {
            return null;
        }

        return Arrays.stream(content.split("\\W+"))
                .filter(word -> !word.isEmpty())
                .max(Comparator.comparingInt(String::length))
                .orElse(null);
    }

    private List<String> getSynonymsFromAI(String word) {
        String promptText = String.format(
                "Provide 5-10 synonyms for the word '%s'. " +
                        "Return only the synonyms as a comma-separated list, without any additional explanation or formatting. " +
                        "Example format: synonym1, synonym2, synonym3",
                word
        );

        try {
            Prompt prompt = new Prompt(promptText);
            String response = chatModel.call(prompt).getResult().getOutput().getText();

            return Arrays.stream(response.split(","))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .collect(Collectors.toList());

        } catch (Exception e) {
            log.error("Error calling AI service for synonyms of word '{}'", word, e);
            throw new RuntimeException("Failed to get AI synonym suggestions: " + e.getMessage(), e);
        }
    }
}
