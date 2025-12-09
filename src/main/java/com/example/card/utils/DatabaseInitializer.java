package com.example.card.utils;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.datasource.init.DatabasePopulatorUtils;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

@Component
@Slf4j
public class DatabaseInitializer implements CommandLineRunner {

    @Autowired
    private DataSource dataSource;

    /**
     * CommandLineRunner接口实现，应用启动时自动执行
     */
    @Override
    public void run(String... args) {
        initializeDatabase();
    }

    /**
     * 检查数据库表是否存在，如果不存在则执行初始化脚本
     */
    public void initializeDatabase() {
        try (Connection connection = dataSource.getConnection()) {
            if (!tableExists(connection, "card_trade_history")) {
                log.info("card_trade_history表不存在，开始初始化数据库...");
                executeInitScript();
                log.info("数据库初始化完成");
            } else {
                log.info("card_trade_history表已存在，跳过数据库初始化");
            }
        } catch (Exception e) {
            log.error("数据库初始化失败", e);
            throw new RuntimeException("数据库初始化失败", e);
        }
    }

    /**
     * 检查指定表是否存在
     */
    private boolean tableExists(Connection connection, String tableName) throws Exception {
        try (Statement statement = connection.createStatement()) {
            String sql = "SELECT COUNT(*) FROM information_schema.tables WHERE table_name = ? AND table_schema = DATABASE()";
            try (java.sql.PreparedStatement ps = connection.prepareStatement(sql)) {
                ps.setString(1, tableName.toLowerCase()); // MySQL默认表名为小写
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return rs.getInt(1) > 0;
                    }
                }
            }
            return false;
        }
    }

    /**
     * 执行数据库初始化脚本
     */
    private void executeInitScript() {
        ResourceDatabasePopulator populator = new ResourceDatabasePopulator();
        populator.addScript(new ClassPathResource("mysql_init.sql"));
        populator.setContinueOnError(false);
        populator.setSeparator(";");
        DatabasePopulatorUtils.execute(populator, dataSource);
    }
}