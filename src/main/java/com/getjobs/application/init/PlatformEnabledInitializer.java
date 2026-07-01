package com.getjobs.application.init;

import com.getjobs.application.entity.ConfigEntity;
import com.getjobs.application.service.ConfigService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * 应用首次启动时自动创建 PLATFORM_ENABLED 配置种子记录（若缺失）
 * 默认启用全部 4 个平台：boss,liepin,51job,zhilian
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class PlatformEnabledInitializer implements CommandLineRunner {

    private final ConfigService configService;

    private static final String CONFIG_KEY = "PLATFORM_ENABLED";
    private static final String DEFAULT_VALUE = "boss,liepin,51job,zhilian";

    @Override
    public void run(String... args) {
        try {
            String existing = configService.getConfigValue(CONFIG_KEY);
            if (existing == null || existing.isBlank()) {
                ConfigEntity entity = new ConfigEntity();
                entity.setConfigKey(CONFIG_KEY);
                entity.setConfigValue(DEFAULT_VALUE);
                entity.setCategory("platform");
                boolean created = configService.createConfig(entity);
                if (created) {
                    log.info("已创建平台开关种子配置: {} = {}", CONFIG_KEY, DEFAULT_VALUE);
                } else {
                    log.warn("创建平台开关种子配置失败（返回 false）: {}", CONFIG_KEY);
                }
            } else {
                log.info("平台开关配置已存在: {} = {}", CONFIG_KEY, existing);
            }
        } catch (Exception e) {
            log.warn("创建平台开关种子配置时发生异常: {}", e.getMessage());
        }
    }
}
