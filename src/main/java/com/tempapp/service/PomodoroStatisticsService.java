package com.tempapp.service;

import com.tempapp.dto.PomodoroDailyStatisticsResponse;
import com.tempapp.dto.PomodoroTaskStatisticsResponse;
import com.tempapp.dto.PomodoroWeeklyStatisticsResponse;
import com.tempapp.entity.PomodoroSession;
import com.tempapp.enums.PomodoroStatus;
import com.tempapp.repository.PomodoroSessionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class PomodoroStatisticsService {

    private final PomodoroSessionRepository pomodoroSessionRepository;

    public PomodoroStatisticsService(
            PomodoroSessionRepository pomodoroSessionRepository
    ) {
        this.pomodoroSessionRepository = pomodoroSessionRepository;
    }

    @Transactional(readOnly = true)
    public PomodoroDailyStatisticsResponse getDailyStatistics(
            UUID userId,
            LocalDate date
    ) {
        validateDate(date);

        List<PomodoroSession> sessions = getCompletedSessions(
                userId,
                date,
                date.plusDays(1)
        );

        return calculateDailyStatistics(date, sessions);
    }

    @Transactional(readOnly = true)
    public PomodoroWeeklyStatisticsResponse getWeeklyStatistics(
            UUID userId,
            LocalDate startDate
    ) {
        validateDate(startDate);

        LocalDate endDate = startDate.plusDays(6);
        LocalDate today = LocalDate.now(ZoneOffset.UTC);

        // Не запрашиваем сессии за будущие дни.
        LocalDate lastDateToInclude = endDate.isAfter(today)
                ? today
                : endDate;

        List<PomodoroSession> sessions = getCompletedSessions(
                userId,
                startDate,
                lastDateToInclude.plusDays(1)
        );

        Map<LocalDate, List<PomodoroSession>> sessionsByDate =
                new LinkedHashMap<>();

        // В ответе всегда семь дней.
        // Для будущих дней останутся нулевые значения.
        for (int i = 0; i < 7; i++) {
            sessionsByDate.put(startDate.plusDays(i), new ArrayList<>());
        }

        for (PomodoroSession session : sessions) {
            LocalDate sessionDate = session.getStartedAt()
                    .withOffsetSameInstant(ZoneOffset.UTC)
                    .toLocalDate();

            List<PomodoroSession> dailySessions =
                    sessionsByDate.get(sessionDate);

            if (dailySessions != null) {
                dailySessions.add(session);
            }
        }

        List<PomodoroDailyStatisticsResponse> dailyStatistics =
                new ArrayList<>();

        long totalSessions = 0;
        long totalWorkSeconds = 0;
        long totalBreakSeconds = 0;

        for (Map.Entry<LocalDate, List<PomodoroSession>> entry
                : sessionsByDate.entrySet()) {

            PomodoroDailyStatisticsResponse daily =
                    calculateDailyStatistics(
                            entry.getKey(),
                            entry.getValue()
                    );

            dailyStatistics.add(daily);

            totalSessions += daily.getCompletedSessions();
            totalWorkSeconds += daily.getTotalWorkSeconds();
            totalBreakSeconds += daily.getTotalBreakSeconds();
        }

        return new PomodoroWeeklyStatisticsResponse(
                startDate,
                endDate,
                totalSessions,
                totalWorkSeconds,
                totalBreakSeconds,
                dailyStatistics
        );
    }

    @Transactional(readOnly = true)
    public List<PomodoroTaskStatisticsResponse> getStatisticsByTask(
            UUID userId,
            LocalDate startDate,
            LocalDate endDate
    ) {
        validateDateRange(startDate, endDate);

        List<PomodoroSession> sessions = getCompletedSessions(
                userId,
                startDate,
                endDate.plusDays(1)
        );

        Map<UUID, TaskStatisticsAccumulator> statistics =
                new LinkedHashMap<>();

        for (PomodoroSession session : sessions) {
            if (session.getTask() == null) {
                continue;
            }

            UUID taskId = session.getTask().getId();

            TaskStatisticsAccumulator accumulator =
                    statistics.computeIfAbsent(
                            taskId,
                            id -> new TaskStatisticsAccumulator(
                                    id,
                                    session.getTask().getTitle()
                            )
                    );

            accumulator.completedSessions++;
            accumulator.totalWorkSeconds +=
                    session.getActualWorkSeconds();
        }

        return statistics.values()
                .stream()
                .map(accumulator -> new PomodoroTaskStatisticsResponse(
                        accumulator.taskId,
                        accumulator.taskTitle,
                        accumulator.completedSessions,
                        accumulator.totalWorkSeconds
                ))
                .sorted(
                        Comparator.comparingLong(
                                PomodoroTaskStatisticsResponse::getTotalWorkSeconds
                        ).reversed()
                )
                .toList();
    }

    private List<PomodoroSession> getCompletedSessions(
            UUID userId,
            LocalDate startDate,
            LocalDate endDate
    ) {
        OffsetDateTime start = startDate
                .atStartOfDay()
                .atOffset(ZoneOffset.UTC);

        OffsetDateTime end = endDate
                .atStartOfDay()
                .atOffset(ZoneOffset.UTC);

        return pomodoroSessionRepository
                .findAllByUserIdAndStatusAndStartedAtGreaterThanEqualAndStartedAtLessThan(
                        userId,
                        PomodoroStatus.COMPLETED,
                        start,
                        end
                );
    }

    private PomodoroDailyStatisticsResponse calculateDailyStatistics(
            LocalDate date,
            List<PomodoroSession> sessions
    ) {
        long totalWorkSeconds = sessions.stream()
                .mapToLong(PomodoroSession::getActualWorkSeconds)
                .sum();

        long totalBreakSeconds = sessions.stream()
                .mapToLong(PomodoroSession::getActualBreakSeconds)
                .sum();

        return new PomodoroDailyStatisticsResponse(
                date,
                sessions.size(),
                totalWorkSeconds,
                totalBreakSeconds
        );
    }

    private void validateDate(LocalDate date) {
        if (date == null) {
            throw new IllegalArgumentException(
                    "Дата обязательна"
            );
        }

        if (date.isAfter(LocalDate.now(ZoneOffset.UTC))) {
            throw new IllegalArgumentException(
                    "Нельзя получить статистику за будущую дату"
            );
        }
    }

    private void validateDateRange(
            LocalDate startDate,
            LocalDate endDate
    ) {
        validateDate(startDate);
        validateDate(endDate);

        if (startDate.isAfter(endDate)) {
            throw new IllegalArgumentException(
                    "Начальная дата не может быть позже конечной"
            );
        }

        if (startDate.plusYears(1).isBefore(endDate)) {
            throw new IllegalArgumentException(
                    "Период статистики не может превышать один год"
            );
        }
    }

    private static class TaskStatisticsAccumulator {

        private final UUID taskId;
        private final String taskTitle;
        private long completedSessions;
        private long totalWorkSeconds;

        private TaskStatisticsAccumulator(
                UUID taskId,
                String taskTitle
        ) {
            this.taskId = taskId;
            this.taskTitle = taskTitle;
        }
    }
}