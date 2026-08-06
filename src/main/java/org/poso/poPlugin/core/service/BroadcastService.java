package org.poso.poPlugin.core.service;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * 广播消息处理.
 *
 * @author : Ban
 * @version : 1.0
 * @createTime: 2026-08-06  12:23
 * @since : 1.0
 */

public class BroadcastService {

    private final JavaPlugin plugin;
    private static final int MAX_BROADCAST_LENGTH = 60; // 最大字符数（可根据需要调整）

    public BroadcastService(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    public void sendBroadcast(String rawMessage) {
        // 如果消息过长，截断并添加省略号
        if (rawMessage.length() > MAX_BROADCAST_LENGTH) {
            rawMessage = rawMessage.substring(0, MAX_BROADCAST_LENGTH) + "...";
        }
        // 构建边框（30个━字符，灰色粗体）
        String line = "§8§l" + "━".repeat(30);
        // 主标题：白色粗体，居中（两侧加空格）
        String title = "§f§l  " + rawMessage + "  ";
        // 副标题：与主标题对齐，上下边框
        String subtitle = line + "\n" + line; // 上下各一行

        Bukkit.getScheduler().runTask(plugin, () -> {
            for (Player player : Bukkit.getOnlinePlayers()) {
                // 显示 Title（主标题显示文字，副标题显示边框）
                player.sendTitle(title, subtitle, 10, 70, 20);
            }
        });
    }
}
