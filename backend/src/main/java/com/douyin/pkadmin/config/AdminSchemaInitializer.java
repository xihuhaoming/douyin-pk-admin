package com.douyin.pkadmin.config;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * 后台自有表建表。游戏服务的业务表由 douyin_pk 服务启动时创建，这里只补审计表。
 *
 * 榜单表 leaderboard_score 例外：周/月榜要能在游戏服务未启动时也能查看，
 * 所以这里也用幂等 DDL 补建，结构与游戏服务侧保持一致。
 */
@Component
public class AdminSchemaInitializer implements ApplicationRunner {

    private final JdbcTemplate jdbc;

    public AdminSchemaInitializer(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void run(ApplicationArguments args) {
        try {
            jdbc.execute("""
                CREATE TABLE IF NOT EXISTS admin_operation_log (
                    id          BIGINT       NOT NULL AUTO_INCREMENT,
                    operator    VARCHAR(64)  NOT NULL DEFAULT '',
                    action      VARCHAR(32)  NOT NULL,
                    target_user VARCHAR(64)  NOT NULL DEFAULT '',
                    anchor      VARCHAR(64)  NOT NULL DEFAULT '',
                    detail      TEXT,
                    created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
                    PRIMARY KEY (id),
                    KEY idx_ao_time (created_at),
                    KEY idx_ao_user (target_user)
                ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
                """);
            System.out.println("[admin] 审计表就绪");
        } catch (Exception e) {
            System.err.println("[admin] 审计表初始化失败（启动不阻断）: " + e.getMessage());
        }

        try {
            jdbc.execute("""
                CREATE TABLE IF NOT EXISTS leaderboard_score (
                    period      VARCHAR(8)   NOT NULL,
                    period_key  VARCHAR(16)  NOT NULL,
                    user_id     VARCHAR(64)  NOT NULL,
                    nickname    VARCHAR(128) NOT NULL DEFAULT '',
                    points      BIGINT       NOT NULL DEFAULT 0,
                    gift_score  BIGINT       NOT NULL DEFAULT 0,
                    anchor      VARCHAR(64)  NOT NULL DEFAULT '',
                    created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
                    updated_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                    PRIMARY KEY (period, period_key, user_id),
                    KEY idx_leaderboard_rank (period, period_key, points DESC, user_id ASC),
                    KEY idx_leaderboard_gift (period, period_key, gift_score DESC, user_id ASC)
                ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
                """);
            System.out.println("[admin] 榜单表就绪");
        } catch (Exception e) {
            System.err.println("[admin] 榜单表初始化失败（启动不阻断）: " + e.getMessage());
        }

        ensureGameTables();
    }

    /**
     * 游戏服务的业务表（积分账户/流水/礼物明细/观众资料）。
     *
     * 这些表本来由 douyin-pk-server 建；后台补发积分、礼物补录会直接读写它们，
     * 这里用幂等 DDL 兜底，保证后台单独启动时补录功能也能用。
     */
    private void ensureGameTables() {
        String[] ddl = {
            """
            CREATE TABLE IF NOT EXISTS point_account (
                user_id     VARCHAR(64)  NOT NULL,
                nickname    VARCHAR(128) NOT NULL DEFAULT '',
                balance     BIGINT       NOT NULL DEFAULT 0,
                version     BIGINT       NOT NULL DEFAULT 0,
                created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
                updated_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                PRIMARY KEY (user_id)
            ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
            """,
            """
            CREATE TABLE IF NOT EXISTS point_ledger (
                id            BIGINT       NOT NULL AUTO_INCREMENT,
                user_id       VARCHAR(64)  NOT NULL,
                delta         BIGINT       NOT NULL,
                balance_after BIGINT       NOT NULL,
                source        VARCHAR(32)  NOT NULL,
                ref_id        VARCHAR(191) NOT NULL,
                operator      VARCHAR(64)  NOT NULL DEFAULT '',
                reason        VARCHAR(255) NOT NULL DEFAULT '',
                anchor        VARCHAR(64)  NOT NULL DEFAULT '',
                created_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
                PRIMARY KEY (id),
                UNIQUE KEY uk_point_ledger_ref (ref_id),
                KEY idx_point_ledger_user (user_id, id),
                KEY idx_point_ledger_time (created_at),
                KEY idx_point_ledger_anchor_time (anchor, created_at)
            ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
            """,
            """
            CREATE TABLE IF NOT EXISTS viewer_gift_record (
                id          BIGINT       NOT NULL AUTO_INCREMENT,
                msg_id      VARCHAR(191) NOT NULL,
                user_id     VARCHAR(64)  NOT NULL,
                anchor      VARCHAR(64)  NOT NULL DEFAULT '',
                room_id     VARCHAR(64)  NOT NULL DEFAULT '',
                gift_id     VARCHAR(128) NOT NULL DEFAULT '',
                gift_name   VARCHAR(128) NOT NULL DEFAULT '',
                gift_count  INT          NOT NULL DEFAULT 1,
                gift_value  BIGINT       NOT NULL DEFAULT 0,
                gift_score  BIGINT       NOT NULL DEFAULT 0,
                team        VARCHAR(16)  NOT NULL DEFAULT '',
                created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
                PRIMARY KEY (id),
                UNIQUE KEY uk_viewer_gift_msg (msg_id),
                KEY idx_viewer_gift_user (user_id, id),
                KEY idx_viewer_gift_anchor_time (anchor, created_at)
            ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
            """,
            """
            CREATE TABLE IF NOT EXISTS viewer_profile (
                user_id          VARCHAR(64)  NOT NULL,
                nickname         VARCHAR(128) NOT NULL DEFAULT '',
                avatar_url       VARCHAR(512) NOT NULL DEFAULT '',
                total_gift_count BIGINT       NOT NULL DEFAULT 0,
                total_gift_value BIGINT       NOT NULL DEFAULT 0,
                total_score      BIGINT       NOT NULL DEFAULT 0,
                win_points       BIGINT       NOT NULL DEFAULT 0,
                level            INT          NOT NULL DEFAULT 0,
                level_name       VARCHAR(32)  NOT NULL DEFAULT '无',
                default_power    INT          NOT NULL DEFAULT 1,
                last_anchor      VARCHAR(64)  NOT NULL DEFAULT '',
                last_room_id     VARCHAR(64)  NOT NULL DEFAULT '',
                first_seen_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
                last_seen_at     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
                PRIMARY KEY (user_id),
                KEY idx_viewer_level_score (level, total_score),
                KEY idx_viewer_last_seen (last_seen_at)
            ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
            """
        };
        for (String sql : ddl) {
            try {
                jdbc.execute(sql);
            } catch (Exception e) {
                System.err.println("[admin] 游戏业务表补建跳过: " + e.getMessage());
            }
        }
    }
}
