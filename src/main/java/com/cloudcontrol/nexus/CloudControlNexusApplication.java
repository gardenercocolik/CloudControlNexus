package com.cloudcontrol.nexus;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Cloud Control Nexus 应用启动类
 * 智能终端云控制平台
 *
 * @author CloudControl
 * @version 1.0.0
 */
@SpringBootApplication
@EnableScheduling
@EnableAsync
@EntityScan(basePackages = {
    "com.cloudcontrol.nexus.modules.user.entity",
    "com.cloudcontrol.nexus.modules.command.entity",
    "com.cloudcontrol.nexus.modules.terminal.entity"
})
@EnableJpaRepositories(basePackages = {
    "com.cloudcontrol.nexus.modules.user.repository",
    "com.cloudcontrol.nexus.modules.command.repository",
    "com.cloudcontrol.nexus.modules.terminal.repository"
})
public class CloudControlNexusApplication {

    public static void main(String[] args) {
        SpringApplication.run(CloudControlNexusApplication.class, args);
    }

}
