package com.mercan.document_analyzer.analytics.service;


import com.mercan.document_analyzer.analytics.dto.InactiveUsersResponseDto;
import com.mercan.document_analyzer.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class AnalyticsService {

    private final UserRepository userRepository;

    public InactiveUsersResponseDto getInactiveUsersCount(LocalDate startDate, LocalDate endDate) {
        log.debug("Calculating inactive users between {} and {}", startDate, endDate);

        if (startDate.isAfter(endDate)) {
            throw new IllegalArgumentException("Start date must be before or equal to end date");
        }

        LocalDateTime startDateTime = startDate.atStartOfDay();
        LocalDateTime endDateTime = endDate.atTime(23, 59, 59);
        LocalDateTime registrationCutoff = endDate.atTime(23, 59, 59);

        Long count = userRepository.countInactiveUsers(registrationCutoff, startDateTime, endDateTime);

        log.info("Found {} inactive users for period {} to {}", count, startDate, endDate);

        return InactiveUsersResponseDto.builder()
                .count(count)
                .startDate(startDate)
                .endDate(endDate)
                .build();
    }
}
