package org.poso.poPlugin;

import org.poso.poPlugin.api.internal.ApiServer;
import org.poso.poPlugin.core.service.PlayerStatsService;
import org.poso.poPlugin.core.service.SeverStatusService;
import org.bukkit.plugin.java.JavaPlugin;
import org.poso.poPlugin.core.config.ConfigManager;

public final class PoPlugin extends JavaPlugin {

    private static PoPlugin instance;
    private ConfigManager configManager;
    private SeverStatusService severStatusService;
    private ApiServer apiServer;

    @Override
    public void onEnable() {
        instance = this;

        // 1. 加载配置
        saveDefaultConfig();
        configManager = new ConfigManager(this);

        // 2. 初始化状态服务
        severStatusService = new SeverStatusService(this);
        PlayerStatsService playerStatsService = new PlayerStatsService(this);

        // 3. 启动 HTTP API 服务器
        if (configManager.isHttpEnabled()) {
            int port = configManager.getHttpPort();
            apiServer = new ApiServer(severStatusService, playerStatsService, port);
            apiServer.start();
            getLogger().info("HTTP API 服务器已启动，端口: " + port);
        } else {
            getLogger().info("HTTP API 已禁用");
        }

        getLogger().info("McStatusPlugin 已启动！");
    }

    @Override
    public void onDisable() {
        // 关闭 HTTP 服务器
        if (apiServer != null) {
            apiServer.stop();
            getLogger().info("HTTP API 服务器已关闭");
        }

        getLogger().info("McStatusPlugin 已卸载！");
    }

    public static PoPlugin getInstance() {
        return instance;
    }

    public ConfigManager getConfigManager() {
        return configManager;
    }

    public SeverStatusService getStatusService() {
        return severStatusService;
    }
}