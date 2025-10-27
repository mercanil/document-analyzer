package com.mercan.document_analyzer.document.service;

import com.mercan.document_analyzer.common.exception.DocumentNotFoundException;
import com.mercan.document_analyzer.data.DocumentBuilder;
import com.mercan.document_analyzer.document.dto.WordFrequencyDto;
import com.mercan.document_analyzer.document.dto.WordFrequencyResponseDto;
import com.mercan.document_analyzer.document.entity.Document;
import com.mercan.document_analyzer.document.repository.DocumentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ai.chat.model.ChatModel;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("DocumentAnalysisService Unit Tests")
class DocumentAnalysisServiceTest {

    @Mock
    private DocumentRepository documentRepository;

    @Mock
    private DocumentContentService documentContentService;

    @Mock
    private ChatModel chatModel;

    @InjectMocks
    private DocumentAnalysisService documentAnalysisService;

    private Document testDocument;
    private static final Long DOCUMENT_ID = 1L;

    @BeforeEach
    void setUp() {
        testDocument = DocumentBuilder.aDocument()
                .withId(DOCUMENT_ID)
                .withName("test-document.txt")
                .withContent("Sample content for testing")
                .build();
    }

    @Test
    void shouldAnalyzeWordFrequency_andReturnTopWords() {
        String content = "contract contract contract letter letter offer";
        when(documentRepository.findById(DOCUMENT_ID)).thenReturn(Optional.of(testDocument));
        when(documentContentService.getDocumentContent(DOCUMENT_ID)).thenReturn(content);

        WordFrequencyResponseDto result = documentAnalysisService.analyzeWordFrequency(DOCUMENT_ID, 10);

        assertThat(result).isNotNull();
        assertThat(result.getDocumentId()).isEqualTo(DOCUMENT_ID);
        assertThat(result.getDocumentName()).isEqualTo(testDocument.getName());
        assertThat(result.getFrequencies()).hasSize(3);

        assertThat(result.getFrequencies().get(0).getWord()).isEqualTo("contract");
        assertThat(result.getFrequencies().get(0).getCount()).isEqualTo(3L);
        assertThat(result.getFrequencies().get(1).getWord()).isEqualTo("letter");
        assertThat(result.getFrequencies().get(1).getCount()).isEqualTo(2L);
    }

    @Test
    void shouldExcludeCommonWords() {
        String content = "The contract and the letter and the offer";
        when(documentRepository.findById(DOCUMENT_ID)).thenReturn(Optional.of(testDocument));
        when(documentContentService.getDocumentContent(DOCUMENT_ID)).thenReturn(content);

        WordFrequencyResponseDto result = documentAnalysisService.analyzeWordFrequency(DOCUMENT_ID, 10);

        assertThat(result.getFrequencies())
                .extracting(WordFrequencyDto::getWord)
                .doesNotContain("the", "and", "a", "of", "i", "you", "me", "we");
    }

    @Test
    void shouldBeCaseInsensitive() {
        String content = "Contract CONTRACT contract Letter LETTER letter";
        when(documentRepository.findById(DOCUMENT_ID)).thenReturn(Optional.of(testDocument));
        when(documentContentService.getDocumentContent(DOCUMENT_ID)).thenReturn(content);

        WordFrequencyResponseDto result = documentAnalysisService.analyzeWordFrequency(DOCUMENT_ID, 10);

        assertThat(result.getFrequencies()).hasSize(2);
        assertThat(result.getFrequencies().getFirst().getCount()).isEqualTo(3L);
    }

    @Test
    void shouldRespectLimitParameter() {
        String content = "one two three four five six seven eight nine ten eleven twelve";
        when(documentRepository.findById(DOCUMENT_ID)).thenReturn(Optional.of(testDocument));
        when(documentContentService.getDocumentContent(DOCUMENT_ID)).thenReturn(content);

        WordFrequencyResponseDto result = documentAnalysisService.analyzeWordFrequency(DOCUMENT_ID, 5);

        assertThat(result.getFrequencies()).hasSize(5);
    }

    @Test
    void shouldHandlePunctuationAndSpecialCharacters() {
        String content = "contract, contract. contract! letter? letter;";
        when(documentRepository.findById(DOCUMENT_ID)).thenReturn(Optional.of(testDocument));
        when(documentContentService.getDocumentContent(DOCUMENT_ID)).thenReturn(content);

        WordFrequencyResponseDto result = documentAnalysisService.analyzeWordFrequency(DOCUMENT_ID, 10);

        assertThat(result.getFrequencies()).hasSize(2);
        assertThat(result.getFrequencies().getFirst().getWord()).isEqualTo("contract");
        assertThat(result.getFrequencies().getFirst().getCount()).isEqualTo(3L);
    }

    @Test
    void shouldHandleEmptyContent() {
        when(documentRepository.findById(DOCUMENT_ID)).thenReturn(Optional.of(testDocument));
        when(documentContentService.getDocumentContent(DOCUMENT_ID)).thenReturn("");

        WordFrequencyResponseDto result = documentAnalysisService.analyzeWordFrequency(DOCUMENT_ID, 10);

        assertThat(result.getFrequencies()).isEmpty();
    }

    @Test
    void shouldHandleContentWithOnlyExcludedWords() {
        // Arrange
        String content = "the and a of i you me we";
        when(documentRepository.findById(DOCUMENT_ID)).thenReturn(Optional.of(testDocument));
        when(documentContentService.getDocumentContent(DOCUMENT_ID)).thenReturn(content);

        // Act
        WordFrequencyResponseDto result = documentAnalysisService.analyzeWordFrequency(DOCUMENT_ID, 10);

        // Assert
        assertThat(result.getFrequencies()).isEmpty();
    }

    @Test
    void shouldThrowDocumentNotFoundException_whenDocumentNotFound() {
        // Arrange
        when(documentRepository.findById(DOCUMENT_ID)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() ->
                documentAnalysisService.analyzeWordFrequency(DOCUMENT_ID, 10))
                .isInstanceOf(DocumentNotFoundException.class)
                .hasMessageContaining("Document not found with id: " + DOCUMENT_ID);
    }

    @ParameterizedTest
    @CsvSource({
            "'contract', 1",
            "'contract contract', 2",
            "'contract contract contract', 3",
            "'Contract CONTRACT contract', 3"
    })
    @DisplayName("Should count word occurrences correctly")
    void shouldCountWordOccurrencesCorrectly(String content, long expectedCount) {
        when(documentRepository.findById(DOCUMENT_ID)).thenReturn(Optional.of(testDocument));
        when(documentContentService.getDocumentContent(DOCUMENT_ID)).thenReturn(content);

        WordFrequencyResponseDto result = documentAnalysisService.analyzeWordFrequency(DOCUMENT_ID, 10);

        assertThat(result.getFrequencies())
                .isNotEmpty()
                .first()
                .satisfies(freq -> {
                    assertThat(freq.getWord()).isEqualTo("contract");
                    assertThat(freq.getCount()).isEqualTo(expectedCount);
                });
    }
}