package com.smart.platform.dispatch.migration;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;

@Slf4j
@Component
@RequiredArgsConstructor
public class ProjectAnalysisMigration implements ApplicationRunner {

    private final JdbcTemplate jdbcTemplate;

    @Override
    public void run(ApplicationArguments args) {
        try {
            jdbcTemplate.execute((Connection connection) -> {
                DatabaseMetaData metadata = connection.getMetaData();
                try (ResultSet columns = metadata.getColumns(connection.getCatalog(), null, "sp_project", "analysis_json")) {
                    if (columns.next()) return null;
                }
                try (var statement = connection.createStatement()) {
                    statement.execute("ALTER TABLE sp_project ADD COLUMN analysis_json LONGTEXT NULL COMMENT 'Project technical profile JSON'");
                }
                return null;
            });
            log.info("项目技术画像字段检查完成");
        } catch (Exception e) {
            log.error("项目技术画像字段初始化失败，请执行 database/database.sql 中的 V-5.1 迁移", e);
        }
    }
}
