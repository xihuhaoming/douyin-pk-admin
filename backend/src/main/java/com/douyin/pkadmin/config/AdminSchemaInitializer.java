package com.douyin.pkadmin.config;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * 后台自有表建表。游戏服务的业务表由 douyin_pk 服务启动时创建，这里只补审计表。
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
    }
}
