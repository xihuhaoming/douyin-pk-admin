package com.douyin.pkadmin.service;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

import javax.sql.DataSource;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 用 H2 的 MySQL 兼容模式跑后台榜单查询与清空。
 * 生产库仍是 MySQL，DDL 见 AdminSchemaInitializer。
 */
class AdminServiceLeaderboardTest {

    private static AnnotationConfigApplicationContext context;
    private static AdminService service;
    private static JdbcTemplate jdbc;

    @BeforeAll
    static void startContext() {
        context = new AnnotationConfigApplicationContext(TestConfig.class);
        service = context.getBean(AdminService.class);
        jdbc = context.getBean(JdbcTemplate.class);
        jdbc.execute("""
            CREATE TABLE leaderboard_score (
                period      VARCHAR(8)   NOT NULL,
                period_key  VARCHAR(16)  NOT NULL,
                user_id     VARCHAR(64)  NOT NULL,
                nickname    VARCHAR(128) NOT NULL DEFAULT '',
                points      BIGINT       NOT NULL DEFAULT 0,
                gift_score  BIGINT       NOT NULL DEFAULT 0,
                anchor      VARCHAR(64)  NOT NULL DEFAULT '',
                created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
                updated_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
                PRIMARY KEY (period, period_key, user_id)
            )
            """);
        jdbc.execute("""
            CREATE TABLE admin_operation_log (
                id          BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
                operator    VARCHAR(64)  NOT NULL DEFAULT '',
                action      VARCHAR(32)  NOT NULL,
                target_user VARCHAR(64)  NOT NULL DEFAULT '',
                anchor      VARCHAR(64)  NOT NULL DEFAULT '',
                detail      TEXT,
                created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP
            )
            """);
    }

    @AfterAll
    static void stopContext() {
        if (context != null) context.close();
    }

    @BeforeEach
    void clean() {
        jdbc.update("DELETE FROM leaderboard_score");
        jdbc.update("DELETE FROM admin_operation_log");
    }

    @Test
    void weeklyLeaderboardRanksByOfficialPoints() {
        LocalDateTime now = LocalDateTime.now(AdminLeaderboardPeriod.ZONE);
        String key = AdminLeaderboardPeriod.periodKey("week", now);
        insert("week", key, "u1", "小明", 300, 1000, "a1");
        insert("week", key, "u2", "小红", 500, 200, "a1");
        insert("week", key, "u3", "小刚", 100, 9000, "a2");

        Map<String, Object> result = service.leaderboard("week", 100, "");

        assertEquals("week", result.get("period"));
        assertEquals(key, result.get("period_key"));
        assertTrue(String.valueOf(result.get("next_reset_at")).length() >= 16,
            "next_reset_at=" + result.get("next_reset_at"));

        @SuppressWarnings("unchecked")
        List<Map<String, Object>> items = (List<Map<String, Object>>) result.get("items");
        assertEquals(3, items.size());
        assertEquals(1, items.get(0).get("rank"));
        assertEquals("u2", items.get(0).get("user_id"));
        assertEquals(500L, items.get(0).get("points"));
        assertEquals("u1", items.get(1).get("user_id"));
        assertEquals("u3", items.get(2).get("user_id"));
    }

    @Test
    void monthlyLeaderboardIsSeparateFromWeekly() {
        LocalDateTime now = LocalDateTime.now(AdminLeaderboardPeriod.ZONE);
        String weekKey = AdminLeaderboardPeriod.periodKey("week", now);
        String monthKey = AdminLeaderboardPeriod.periodKey("month", now);
        insert("week", weekKey, "u1", "小明", 300, 0, "a1");
        insert("month", monthKey, "u2", "小红", 500, 0, "a1");

        Map<String, Object> week = service.leaderboard("week", 100, "");
        Map<String, Object> month = service.leaderboard("month", 100, "");

        @SuppressWarnings("unchecked")
        List<Map<String, Object>> weekItems = (List<Map<String, Object>>) week.get("items");
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> monthItems = (List<Map<String, Object>>) month.get("items");

        assertEquals(1, weekItems.size());
        assertEquals("u1", weekItems.get(0).get("user_id"));
        assertEquals(1, monthItems.size());
        assertEquals("u2", monthItems.get(0).get("user_id"));
    }

    @Test
    void anchorFilterNarrowsBoard() {
        LocalDateTime now = LocalDateTime.now(AdminLeaderboardPeriod.ZONE);
        String key = AdminLeaderboardPeriod.periodKey("week", now);
        insert("week", key, "u1", "小明", 300, 0, "a1");
        insert("week", key, "u2", "小红", 500, 0, "a2");

        Map<String, Object> result = service.leaderboard("week", 100, "a1");

        @SuppressWarnings("unchecked")
        List<Map<String, Object>> items = (List<Map<String, Object>>) result.get("items");
        assertEquals(1, items.size());
        assertEquals("u1", items.get(0).get("user_id"));
    }

    @Test
    void manualResetClearsCurrentBucketAndKeepsAudit() {
        LocalDateTime now = LocalDateTime.now(AdminLeaderboardPeriod.ZONE);
        String key = AdminLeaderboardPeriod.periodKey("week", now);
        insert("week", key, "u1", "小明", 300, 0, "a1");

        Map<String, Object> result = service.resetLeaderboard("week", "运营A");

        assertEquals(1, result.get("removed"));
        Map<String, Object> after = service.leaderboard("week", 100, "");
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> items = (List<Map<String, Object>>) after.get("items");
        assertTrue(items.isEmpty());

        Integer logs = jdbc.queryForObject(
            "SELECT COUNT(*) FROM admin_operation_log WHERE action = 'LEADERBOARD_RESET'", Integer.class);
        assertEquals(1, logs);
    }

    @Test
    void limitIsCappedAtOneHundred() {
        LocalDateTime now = LocalDateTime.now(AdminLeaderboardPeriod.ZONE);
        String key = AdminLeaderboardPeriod.periodKey("week", now);
        for (int i = 0; i < 120; i++) {
            insert("week", key, "u" + i, "用户" + i, i, 0, "a1");
        }

        Map<String, Object> result = service.leaderboard("week", 500, "");

        assertEquals(100, result.get("limit"));
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> items = (List<Map<String, Object>>) result.get("items");
        assertEquals(100, items.size());
    }

    @Test
    void adminPointAdjustAlsoFeedsTheLeaderboard() {
        LocalDateTime now = LocalDateTime.now(AdminLeaderboardPeriod.ZONE);
        String weekKey = AdminLeaderboardPeriod.periodKey("week", now);
        String monthKey = AdminLeaderboardPeriod.periodKey("month", now);

        // 后台补发会写 point_ledger 与 point_account，这里只验证榜单同步
        jdbc.execute("""
            CREATE TABLE IF NOT EXISTS point_account (
                user_id     VARCHAR(64)  NOT NULL PRIMARY KEY,
                nickname    VARCHAR(128) NOT NULL DEFAULT '',
                balance     BIGINT       NOT NULL DEFAULT 0,
                version     BIGINT       NOT NULL DEFAULT 0,
                created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
                updated_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP
            )
            """);
        jdbc.execute("""
            CREATE TABLE IF NOT EXISTS point_ledger (
                id            BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
                user_id       VARCHAR(64)  NOT NULL,
                delta         BIGINT       NOT NULL,
                balance_after BIGINT       NOT NULL,
                source        VARCHAR(32)  NOT NULL,
                ref_id        VARCHAR(191) NOT NULL,
                operator      VARCHAR(64)  NOT NULL DEFAULT '',
                reason        VARCHAR(255) NOT NULL DEFAULT '',
                anchor        VARCHAR(64)  NOT NULL DEFAULT '',
                created_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
                CONSTRAINT uk_point_ledger_ref UNIQUE (ref_id)
            )
            """);

        Map<String, Object> result = service.adjustPoints(
            "u9", 250, "补偿", "req-lb-1", "a1", "运营A", "小明");
        assertEquals(true, result.get("applied"));

        Map<String, Object> week = service.leaderboard("week", 100, "");
        Map<String, Object> month = service.leaderboard("month", 100, "");

        @SuppressWarnings("unchecked")
        List<Map<String, Object>> weekItems = (List<Map<String, Object>>) week.get("items");
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> monthItems = (List<Map<String, Object>>) month.get("items");

        assertEquals(1, weekItems.size());
        assertEquals("u9", weekItems.get(0).get("user_id"));
        assertEquals(250L, weekItems.get(0).get("points"));
        assertEquals(1, monthItems.size(), "补发也要进月榜");
        assertEquals(250L, monthItems.get(0).get("points"));
        assertEquals(weekKey, week.get("period_key"));
        assertEquals(monthKey, month.get("period_key"));
    }

    private void insert(
        String period, String periodKey, String userId, String nickname,
        long points, long giftScore, String anchor
    ) {
        jdbc.update("""
            INSERT INTO leaderboard_score(
                period, period_key, user_id, nickname, points, gift_score, anchor
            ) VALUES(?, ?, ?, ?, ?, ?, ?)
            """, period, periodKey, userId, nickname, points, giftScore, anchor);
    }

    @Configuration
    static class TestConfig {

        @Bean
        DataSource dataSource() {
            DriverManagerDataSource ds = new DriverManagerDataSource();
            ds.setDriverClassName("org.h2.Driver");
            ds.setUrl("jdbc:h2:mem:admin;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1");
            ds.setUsername("sa");
            ds.setPassword("");
            return ds;
        }

        @Bean
        JdbcTemplate jdbcTemplate(DataSource dataSource) {
            return new JdbcTemplate(dataSource);
        }

        @Bean
        StringRedisTemplate stringRedisTemplate() {
            // 榜单查询不依赖 Redis，这里 mock 掉连接工厂即可
            StringRedisTemplate template = new StringRedisTemplate();
            template.setConnectionFactory(Mockito.mock(RedisConnectionFactory.class));
            template.afterPropertiesSet();
            return template;
        }

        @Bean
        AdminService adminService(JdbcTemplate jdbcTemplate, StringRedisTemplate redis) {
            return new AdminService(jdbcTemplate, redis);
        }
    }
}
