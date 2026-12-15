package com.douyin.pkadmin.service;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * 后台榜单周期边界必须与游戏服务一致：
 * 周榜每周五 19:00 清空，月榜每月 1 日 00:00 清空。
 */
class AdminLeaderboardPeriodTest {

    private static final String WEEK = AdminLeaderboardPeriod.PERIOD_WEEK;
    private static final String MONTH = AdminLeaderboardPeriod.PERIOD_MONTH;

    @Test
    void weekStartsAtFridayNineteen() {
        LocalDateTime friday19 = LocalDateTime.of(2026, 12, 11, 19, 0);
        assertEquals(friday19, AdminLeaderboardPeriod.currentStart(WEEK, friday19));

        LocalDateTime justBefore = LocalDateTime.of(2026, 12, 11, 18, 59);
        assertEquals(
            LocalDateTime.of(2026, 12, 4, 19, 0),
            AdminLeaderboardPeriod.currentStart(WEEK, justBefore));
    }

    @Test
    void weekEndIsNextFridayNineteen() {
        LocalDateTime friday19 = LocalDateTime.of(2026, 12, 11, 19, 0);
        assertEquals(
            LocalDateTime.of(2026, 12, 18, 19, 0),
            AdminLeaderboardPeriod.currentEnd(WEEK, friday19));
    }

    @Test
    void monthStartsAtFirstDayMidnight() {
        LocalDateTime mid = LocalDateTime.of(2026, 12, 14, 10, 30);
        assertEquals(
            LocalDateTime.of(2026, 12, 1, 0, 0),
            AdminLeaderboardPeriod.currentStart(MONTH, mid));
        assertEquals(
            LocalDateTime.of(2027, 1, 1, 0, 0),
            AdminLeaderboardPeriod.currentEnd(MONTH, mid));
    }

    @Test
    void periodKeysMatchExpectedFormat() {
        assertEquals("2026M12", AdminLeaderboardPeriod.periodKey(MONTH, LocalDateTime.of(2026, 12, 14, 9, 0)));
        assertEquals("2027M01", AdminLeaderboardPeriod.periodKey(MONTH, LocalDateTime.of(2027, 1, 1, 0, 0)));
    }

    @Test
    void unknownPeriodFallsBackToWeek() {
        assertEquals(WEEK, AdminLeaderboardPeriod.normalizePeriod("quarter"));
        assertEquals(WEEK, AdminLeaderboardPeriod.normalizePeriod(null));
        assertEquals(MONTH, AdminLeaderboardPeriod.normalizePeriod("MONTH"));
    }
}
