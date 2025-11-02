package com.cloudcontrol.nexus.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * 数据库配置类
 *
 * @author CloudControl
 */
@Configuration
@EnableJpaRepositories(basePackages = "com.cloudcontrol.nexus.modules")
@EnableTransactionManagement
public class DatabaseConfig {
    // JPA和事务管理已经在主配置类中启用，这里可以添加额外的数据库相关配置
}
