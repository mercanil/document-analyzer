package com.mercan.document_analyzer.analytics.service;


import com.mercan.document_analyzer.analytics.dto.InactiveUsersResponseDto;
import com.mercan.document_analyzer.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AnalyticsServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private AnalyticsService analyticsService;

    private LocalDate startDate;
    private LocalDate endDate;

    @BeforeEach
    void setUp() {
        startDate = LocalDate.of(2024, 6, 1);
        endDate = LocalDate.of(2024, 7, 1);
    }

    @Test
    void shouldReturnInactiveUsersCount_whenValidDateRange() {
        Long expectedCount = 15L;
        when(userRepository.countInactiveUsers(
                any(LocalDateTime.class),
                any(LocalDateTime.class),
                any(LocalDateTime.class)
        )).thenReturn(expectedCount);

        InactiveUsersResponseDto result = analyticsService.getInactiveUsersCount(startDate, endDate);

        assertThat(result).isNotNull();
        assertThat(result.getCount()).isEqualTo(expectedCount);
        assertThat(result.getStartDate()).isEqualTo(startDate);
        assertThat(result.getEndDate()).isEqualTo(endDate);

        verify(userRepository, times(1)).countInactiveUsers(
                any(LocalDateTime.class),
                any(LocalDateTime.class),
                any(LocalDateTime.class)
        );
    }


    @Test
    @DisplayName("Should convert dates to correct LocalDateTime with time boundaries")
    void shouldConvertDatesToCorrectLocalDateTime() {

        when(userRepository.countInactiveUsers(
                any(LocalDateTime.class),
                any(LocalDateTime.class),
                any(LocalDateTime.class)
        )).thenReturn(5L);


        analyticsService.getInactiveUsersCount(startDate, endDate);

        verify(userRepository).countInactiveUsers(
                argThat(registrationCutoff ->
                        registrationCutoff.equals(endDate.atTime(23, 59, 59))),
                argThat(start ->
                        start.equals(startDate.atStartOfDay())),
                argThat(end ->
                        end.equals(endDate.atTime(23, 59, 59)))
        );
    }


    @Test
    @DisplayName("Should throw IllegalArgumentException when start date is after end date")
    void shouldThrowException_whenStartDateAfterEndDate() {

        LocalDate invalidStartDate = LocalDate.of(2024, 7, 1);
        LocalDate invalidEndDate = LocalDate.of(2024, 6, 1);


        assertThatThrownBy(() ->
                analyticsService.getInactiveUsersCount(invalidStartDate, invalidEndDate))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Start date must be before or equal to end date");

        verify(userRepository, never()).countInactiveUsers(
                any(LocalDateTime.class),
                any(LocalDateTime.class),
                any(LocalDateTime.class)
        );
    }

    @Test
    @DisplayName("Should throw NullPointerException when start date is null")
    void shouldThrowException_whenStartDateIsNull() {
        assertThatThrownBy(() ->
                analyticsService.getInactiveUsersCount(null, endDate))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    @DisplayName("Should throw NullPointerException when end date is null")
    void shouldThrowException_whenEndDateIsNull() {
        assertThatThrownBy(() ->
                analyticsService.getInactiveUsersCount(startDate, null))
                .isInstanceOf(NullPointerException.class);
    }
}