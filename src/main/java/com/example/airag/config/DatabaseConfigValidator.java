package com.example.airag.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;

@Slf4j
@Component
public class DatabaseConfigValidator {

    private final DataSource dataSource;

    public DatabaseConfigValidator(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void validateDatabaseConfiguration() {
        log.info("=== 数据库配置验证开始 ===");

        try (Connection connection = dataSource.getConnection()) {
            // 验证数据库连接
            log.info("✓ 数据库连接成功");
            log.info("  - URL: {}", connection.getMetaData().getURL());
            log.info("  - 用户名: {}", connection.getMetaData().getUserName());

            // 验证 pgvector 扩展
            try (ResultSet rs = connection.createStatement().executeQuery(
                    "SELECT extname, extversion FROM pg_extension WHERE extname = 'vector'")) {
                if (rs.next()) {
                    log.info("✓ pgvector 扩展已安装");
                    log.info("  - 版本: {}", rs.getString("extversion"));
                } else {
                    log.error("✗ pgvector 扩展未安装");
                }
            }

            // 验证表结构
            validateTableStructure(connection);

            // 验证 Flyway 迁移
            validateFlywayMigrations(connection);

        } catch (SQLException e) {
            log.error("数据库配置验证失败", e);
        }

        log.info("=== 数据库配置验证完成 ===");
    }

    private void validateTableStructure(Connection connection) throws SQLException {
        // 验证 documents 表
        try (ResultSet rs = connection.createStatement().executeQuery(
                "SELECT COUNT(*) FROM documents")) {
            log.info("✓ documents 表存在");
        } catch (SQLException e) {
            log.error("✗ documents 表不存在或无法访问");
        }

        // 验证 knowledge 表
        try (ResultSet rs = connection.createStatement().executeQuery(
                "SELECT COUNT(*) FROM knowledge")) {
            log.info("✓ knowledge 表存在");
        } catch (SQLException e) {
            log.error("✗ knowledge 表不存在或无法访问");
        }
    }

    private void validateFlywayMigrations(Connection connection) throws SQLException {
        try (ResultSet rs = connection.createStatement().executeQuery(
                "SELECT COUNT(*) as migration_count FROM flyway_schema_history")) {
            if (rs.next()) {
                int migrationCount = rs.getInt("migration_count");
                log.info("✓ Flyway 迁移记录: {} 个", migrationCount);

                // 显示最新的迁移
                try (ResultSet latestRs = connection.createStatement().executeQuery(
                        "SELECT version, description, success FROM flyway_schema_history ORDER BY installed_rank DESC LIMIT 3")) {
                    log.info("  最新迁移:");
                    while (latestRs.next()) {
                        String status = latestRs.getBoolean("success") ? "✓" : "✗";
                        log.info("    {} {}- {}", status, latestRs.getString("version"), latestRs.getString("description"));
                    }
                }
            }
        } catch (SQLException e) {
            log.error("✗ Flyway 迁移表不存在");
        }
    }
}
