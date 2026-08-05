package org.poso.poPlugin.core.config;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * .
 *
 * @author : Ban
 * @version : 1.0
 * @createTime: 2026-08-04  01:05
 * @since : 1.0
 */

public class ConfigManager {

    private final JavaPlugin plugin;
    private FileConfiguration config;

    public ConfigManager(JavaPlugin plugin) {
        this.plugin = plugin;
        reload();
    }

    public void reload() {
        plugin.reloadConfig();
        this.config = plugin.getConfig();
    }

    /**
     * 获取 HTTP 服务端口
     */
    public int getHttpPort() {
        return config.getInt("http.port", 8080);
    }

    /**
     * HTTP 服务是否启用
     */
    public boolean isHttpEnabled() {
        return config.getBoolean("http.enabled", true);
    }

    /**
     * 获取查询超时时间（毫秒）
     */
    public int getTimeout() {
        return config.getInt("timeout", 5000);
    }

    /**
     * 获取缓存 TTL（秒）
     */
    public int getCacheTtl() {
        return config.getInt("cache-ttl", 30);
    }

    /**
     * 获取要监控的服务器列表
     * 返回 List<Map<String, String>>，每个 Map 包含 "name" 和 "host"
     */
    public List<Map<String, String>> getServers() {
        List<Map<String, String>> result = new ArrayList<>();
        List<?> raw = config.getList("servers");
        if (raw == null) {
            return result;
        }

        for (Object item : raw) {
            if (item instanceof Map) {
                @SuppressWarnings("unchecked")
                Map<String, String> map = (Map<String, String>) item;
                if (map.containsKey("name") && map.containsKey("host")) {
                    result.add(map);
                }
            }
        }
        return result;
    }

    /**
     * 获取当前服务器的名称
     * 从配置中查找 host 为 "self" 的服务器
     */
    public String getCurrentServerName() {
        for (Map<String, String> server : getServers()) {
            if ("self".equalsIgnoreCase(server.get("host"))) {
                return server.get("name");
            }
        }
        return "当前服务器";
    }
}
