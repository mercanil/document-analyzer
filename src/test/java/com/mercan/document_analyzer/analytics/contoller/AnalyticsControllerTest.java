package com.mercan.document_analyzer.analytics.contoller;


import com.fasterxml.jackson.databind.ObjectMapper;

import com.mercan.document_analyzer.analytics.dto.InactiveUsersResponseDto;
import com.mercan.document_analyzer.analytics.service.AnalyticsService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;

import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


@WebMvcTest(AnalyticsController.class)
@DisplayName("AnalyticsController Unit Tests")
class AnalyticsControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private AnalyticsService analyticsService;

    private static final String BASE_URL = "/api/v1/analytics";

    @Test
    void shouldReturnInactiveUsersCount() throws Exception {

        LocalDate startDate = LocalDate.of(2024, 6, 1);
        LocalDate endDate = LocalDate.of(2024, 7, 1);

        InactiveUsersResponseDto response = InactiveUsersResponseDto.builder()
                .count(15L)
                .startDate(startDate)
                .endDate(endDate)
                .build();

        when(analyticsService.getInactiveUsersCount(any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(response);

        mockMvc.perform(get(BASE_URL + "/inactive-users")
                        .param("startDate", "2024-06-01")
                        .param("endDate", "2024-07-01")
                        .contentType(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.count", is(15)))
                .andExpect(jsonPath("$.startDate", is("2024-06-01")))
                .andExpect(jsonPath("$.endDate", is("2024-07-01")));

        verify(analyticsService, times(1)).getInactiveUsersCount(startDate, endDate);
    }

    @Test
    void shouldHandleZeroInactiveUsers() throws Exception {
        LocalDate startDate = LocalDate.of(2024, 6, 1);
        LocalDate endDate = LocalDate.of(2024, 7, 1);

        InactiveUsersResponseDto response = InactiveUsersResponseDto.builder()
                .count(0L)
                .startDate(startDate)
                .endDate(endDate)
                .build();

        when(analyticsService.getInactiveUsersCount(any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(response);

        mockMvc.perform(get(BASE_URL + "/inactive-users")
                        .param("startDate", "2024-06-01")
                        .param("endDate", "2024-07-01"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.count", is(0)));
    }

    @Test
    void shouldReturn400_whenStartDateMissing() throws Exception {
        mockMvc.perform(get(BASE_URL + "/inactive-users")
                        .param("endDate", "2024-07-01"))
                .andExpect(status().isBadRequest());

        verify(analyticsService, never()).getInactiveUsersCount(any(), any());
    }

    @Test
    void shouldReturn400_whenEndDateMissing() throws Exception {
        mockMvc.perform(get(BASE_URL + "/inactive-users")
                        .param("startDate", "2024-06-01"))
                .andExpect(status().isBadRequest());

        verify(analyticsService, never()).getInactiveUsersCount(any(), any());
    }


    @Test
    void shouldReturn400_whenStartDateAfterEndDate() throws Exception {
        when(analyticsService.getInactiveUsersCount(any(LocalDate.class), any(LocalDate.class)))
                .thenThrow(new IllegalArgumentException("Start date must be before or equal to end date"));

        mockMvc.perform(get(BASE_URL + "/inactive-users")
                        .param("startDate", "2024-07-01")
                        .param("endDate", "2024-06-01"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error", is("Bad Request")))
                .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers
                        .containsString("Start date must be before or equal to end date")));
    }
}