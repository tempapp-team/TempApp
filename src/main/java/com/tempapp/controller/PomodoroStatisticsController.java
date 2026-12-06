package com.tempapp.controller;

import com.tempapp.dto.PomodoroDailyStatisticsResponse;
import com.tempapp.dto.PomodoroTaskStatisticsResponse;
import com.tempapp.dto.PomodoroWeeklyStatisticsResponse;
import com.tempapp.exception.ResourceNotFoundException;
import com.tempapp.repository.UserRepository;
import com.tempapp.service.PomodoroStatisticsService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/pomodoro-statistics")
public class PomodoroStatisticsController {

    private final PomodoroStatisticsService pomodoroStatisticsService;
    private final UserRepository userRepository;

    public PomodoroStatisticsController(
            PomodoroStatisticsService pomodoroStatisticsService,
            UserRepository userRepository
    ) {
        this.pomodoroStatisticsService = pomodoroStatisticsService;
        this.userRepository = userRepository;
    }

    @GetMapping("/daily")
    public PomodoroDailyStatisticsResponse getDailyStatistics(
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate date,
            Authentication authentication
    ) {
        UUID userId = getCurrentUserId(authentication);

        return pomodoroStatisticsService.getDailyStatistics(
                userId,
                date
        );
    }

    @GetMapping("/weekly")
    public PomodoroWeeklyStatisticsResponse getWeeklyStatistics(
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate startDate,
            Authentication authentication
    ) {
        UUID userId = getCurrentUserId(authentication);

        return pomodoroStatisticsService.getWeeklyStatistics(
                userId,
                startDate
        );
    }

    @GetMapping("/by-task")
    public List<PomodoroTaskStatisticsResponse> getStatisticsByTask(
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate startDate,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate endDate,

            Authentication authentication
    ) {
        UUID userId = getCurrentUserId(authentication);

        return pomodoroStatisticsService.getStatisticsByTask(
                userId,
                startDate,
                endDate
        );
    }

    private UUID getCurrentUserId(Authentication authentication) {
        return userRepository.findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Пользователь не найден")
                )
                .getId();
    }
}