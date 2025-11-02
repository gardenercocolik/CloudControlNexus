package com.cloudcontrol.nexus.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.jdbc.core.JdbcTemplate;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.SQLException;

/**
 * 数据库初始化配置类
 *
 * @author CloudControl
 */
@Configuration
public class DatabaseInitConfig implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(DatabaseInitConfig.class);

    @Autowired
    private DataSource dataSource;

    @Autowired
    private Environment environment;

    @Override
    public void run(String... args) throws Exception {
        logger.info("开始数据库初始化...");

        try (Connection connection = dataSource.getConnection()) {
            DatabaseMetaData metaData = connection.getMetaData();

            logger.info("数据库连接信息:");
            logger.info("  - 数据库产品名称: {}", metaData.getDatabaseProductName());
            logger.info("  - 数据库产品版本: {}", metaData.getDatabaseProductVersion());
            logger.info("  - 数据库驱动名称: {}", metaData.getDriverName());
            logger.info("  - 数据库驱动版本: {}", metaData.getDriverVersion());
            logger.info("  - 数据库URL: {}", metaData.getURL());
            logger.info("  - 用户名: {}", metaData.getUserName());

            // 检查连接是否有效
            if (connection.isValid(5)) {
                logger.info("数据库连接正常");
            } else {
                logger.warn("数据库连接异常");
            }

            // 显示当前数据库配置
            logger.info("数据库配置信息:");
            logger.info("  - 最大连接数: {}", environment.getProperty("spring.datasource.hikari.maximum-pool-size", "20"));
            logger.info("  - 最小空闲连接数: {}", environment.getProperty("spring.datasource.hikari.minimum-idle", "5"));
            logger.info("  - 连接超时: {}ms", environment.getProperty("spring.datasource.hikari.connection-timeout", "30000"));
            logger.info("  - 空闲超时: {}ms", environment.getProperty("spring.datasource.hikari.idle-timeout", "600000"));
            logger.info("  - 最大生命周期: {}ms", environment.getProperty("spring.datasource.hikari.max-lifetime", "1800000"));

        } catch (SQLException e) {
            logger.error("数据库初始化失败: {}", e.getMessage(), e);
            throw e;
        }

        logger.info("数据库初始化完成");
    }
}
