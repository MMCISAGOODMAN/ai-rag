package com.example.airag.config;

import org.flywaydb.core.Flyway;
import org.springframework.boot.autoconfigure.flyway.FlywayMigrationInitializer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.DependsOn;

import javax.sql.DataSource;

@Configuration
public class FlywayConfig {

    /**
     * Flyway 配置 - 使用 Spring Boot 自动配置的数据源
     * 这样会与 application.yml 中的数据库配置保持一致
     */
    @Bean(initMethod = "migrate")
    @DependsOn("dataSource")
    public Flyway flyway(DataSource dataSource) {
        return Flyway.configure()
                .dataSource(dataSource)  // 使用 Spring Boot 配置的数据源
                .baselineOnMigrate(true)
                .baselineVersion("1")
                .locations("classpath:db/migration")
                .outOfOrder(false)
                .validateOnMigrate(true)
                .cleanDisabled(true)  // 生产环境禁用 clean
                .load();
    }

    /**
     * 确保 Flyway 在应用启动时执行迁移
     */
    @Bean
    public FlywayMigrationInitializer flywayInitializer(Flyway flyway) {
        return new FlywayMigrationInitializer(flyway);
    }
}