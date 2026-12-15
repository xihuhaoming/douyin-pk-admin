package com.douyin.pkadmin.service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.temporal.TemporalAdjusters;
import java.time.temporal.WeekFields;

/**
 * 周榜 / 月榜的周期分界，与游戏服务 douyin-pk-server 的 LeaderboardPeriod 保持一致。
 *
 *  - 周榜：每周五 19:00 清空，一"周"从周五 19:00 开始；
 *  - 月榜：每月 1 日 00:00 清空，一"月"从当月 1 日 00:00 开始。
 */
public final class AdminLeaderboardPeriod {

    public static final ZoneId ZONE = ZoneId.of("Asia/Shanghai");

    public static final int WEEK_RESET_HOUR = 19;

    public static final String PERIOD_WEEK = "week";
    public static final String PERIOD_MONTH = "month";

    private AdminLeaderboardPeriod() {
    }

    public static String normalizePeriod(String period) {
        if (period == null) return PERIOD_WEEK;
        String value = period.trim().toLowerCase(java.util.Locale.ROOT);
        return PERIOD_MONTH.equals(value) ? PERIOD_MONTH : PERIOD_WEEK;
    }

    public static LocalDateTime now() {
        return LocalDateTime.now(ZONE);
    }

    public static String periodKey(String period, LocalDateTime now) {
        return PERIOD_WEEK.equals(normalizePeriod(period))
            ? weekKey(now)
            : monthKey(now);
    }

    public static LocalDateTime currentStart(String period, LocalDateTime now) {
        return PERIOD_WEEK.equals(normalizePeriod(period))
            ? weekStart(now)
            : monthStart(now);
    }

    public static LocalDateTime currentEnd(String period, LocalDateTime now) {
        return PERIOD_WEEK.equals(normalizePeriod(period))
            ? weekStart(now).plusWeeks(1)
            : monthStart(now).plusMonths(1);
    }

    /** 周榜起点：最近一个"周五 19:00"。 */
    private static LocalDateTime weekStart(LocalDateTime now) {
        LocalDateTime candidate = LocalDateTime.of(
            now.toLocalDate().with(TemporalAdjusters.previousOrSame(DayOfWeek.FRIDAY)),
            LocalTime.of(WEEK_RESET_HOUR, 0));
        if (candidate.isAfter(now)) {
            candidate = candidate.minusWeeks(1);
        }
        return candidate;
    }

    private static String weekKey(LocalDateTime now) {
        LocalDate friday = now.toLocalDate()
            .with(TemporalAdjusters.previousOrSame(DayOfWeek.FRIDAY));
        WeekFields iso = WeekFields.ISO;
        return String.format("%dW%02d", friday.get(iso.weekBasedYear()), friday.get(iso.weekOfWeekBasedYear()));
    }

    private static LocalDateTime monthStart(LocalDateTime now) {
        return LocalDateTime.of(now.toLocalDate().withDayOfMonth(1), LocalTime.MIDNIGHT);
    }

    private static String monthKey(LocalDateTime now) {
        return String.format("%dM%02d", now.getYear(), now.getMonthValue());
    }
}
