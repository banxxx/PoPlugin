package org.poso.poPlugin.core.service;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.Statistic;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.poso.poPlugin.model.PlayerStats;

import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import java.util.logging.Level;

/**
 * 玩家统计数据查询服务.
 *
 * @author : Ban
 * @version : 1.0
 * @createTime: 2026-08-04  17:29
 * @since : 1.0
 */

public class PlayerStatsService {

    private final JavaPlugin plugin;
    private static final long TASK_TIMEOUT_MS = 3000;

    public PlayerStatsService(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    /**
     * 根据玩家名称查询统计数据（同步等待主线程执行）
     *
     * @param playerName 玩家名称（不区分大小写）
     * @return PlayerStats 对象，包含数据或错误信息
     */
    public PlayerStats getPlayerStats(String playerName) {
        CountDownLatch latch = new CountDownLatch(1);
        AtomicReference<PlayerStats> resultRef = new AtomicReference<>();

        Bukkit.getScheduler().runTask(plugin, () -> {
            try {
                resultRef.set(fetchStatsSync(playerName));
            } catch (Exception e) {
                PlayerStats errorStats = new PlayerStats(playerName);
                errorStats.setError("获取统计数据异常: " + e.getMessage());
                plugin.getLogger().log(Level.SEVERE, "获取玩家 " + playerName + " 统计异常", e);
                resultRef.set(errorStats);
            } finally {
                latch.countDown();
            }
        });

        try {
            if (latch.await(TASK_TIMEOUT_MS, TimeUnit.MILLISECONDS)) {
                return resultRef.get();
            } else {
                PlayerStats timeoutStats = new PlayerStats(playerName);
                timeoutStats.setError("查询超时，请稍后重试");
                return timeoutStats;
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("等待主线程任务被中断", e);
        }
    }

    /**
     * 在主线程同步执行统计获取（须在 runTask 中调用）
     */
    private PlayerStats fetchStatsSync(String playerName) {
        PlayerStats stats = new PlayerStats(playerName);

        OfflinePlayer offlinePlayer = Bukkit.getOfflinePlayer(playerName);

        // 检查玩家是否曾经进入过服务器
        if (!offlinePlayer.hasPlayedBefore()) {
            stats.setError("玩家 " + playerName + " 未曾进入过此服务器");
            return stats;
        }

        // ----- 获取在线状态 -----
        Player onlinePlayer = Bukkit.getPlayerExact(playerName);
        boolean isOnline = onlinePlayer != null && onlinePlayer.isOnline();
        stats.setOnline(isOnline);

        // ----- 获取 UUID 后 6 位 -----
        UUID uuid = offlinePlayer.getUniqueId();
        String uuidStr = uuid.toString().replace("-", "");
        String suffix = uuidStr.length() >= 6 ? uuidStr.substring(uuidStr.length() - 6) : uuidStr;
        stats.setUuidSuffix(suffix);

        try {
            // ----- 原有统计 -----
            // 总游玩时间（Tick → 分钟）
            int ticks = offlinePlayer.getStatistic(Statistic.TOTAL_WORLD_TIME);
            long minutes = ticks / (20 * 60);
            stats.setTotalPlayTimeMinutes(minutes);

            // ----- 格式化在线时长（超过200分钟显示为小时+分钟）-----
            String formatted = formatPlayTime(minutes);
            stats.setPlayTimeFormatted(formatted);

            stats.setDeaths(offlinePlayer.getStatistic(Statistic.DEATHS));
            stats.setMobKills(offlinePlayer.getStatistic(Statistic.MOB_KILLS));
            stats.setPlayerKills(offlinePlayer.getStatistic(Statistic.PLAYER_KILLS));
            stats.setJumps(offlinePlayer.getStatistic(Statistic.JUMP));

            // ----- 新增统计（均可在游戏统计页面查看）-----
            // 1. 摔落距离：单位厘米 → 转换为米
            int fallCm = offlinePlayer.getStatistic(Statistic.FALL_ONE_CM);
            stats.setFallDistanceMeters(fallCm / 100);

            // 2. 村民交易次数
            stats.setVillagerTrades(offlinePlayer.getStatistic(Statistic.TRADED_WITH_VILLAGER));

            // 3. 打开箱子次数
            stats.setChestsOpened(offlinePlayer.getStatistic(Statistic.CHEST_OPENED));

            // 4. 造成伤害量（单位：伤害值，1点伤害 = 半颗心）
            // 统计值单位为 0.1 颗心，除以 10 得到颗心数
            double damageHearts = offlinePlayer.getStatistic(Statistic.DAMAGE_DEALT) / 10.0;
            stats.setDamageDealt(damageHearts);

            // 5. 捕鱼数
            stats.setFishCaught(offlinePlayer.getStatistic(Statistic.FISH_CAUGHT));

            stats.setError(null);

        } catch (IllegalArgumentException e) {
            // 某些统计可能在旧版本中不支持（但 26.2 均支持），捕获异常降级
            stats.setError("获取统计失败: " + e.getMessage());
            plugin.getLogger().log(Level.WARNING, "获取 " + playerName + " 统计时出现参数异常", e);
        } catch (Exception e) {
            stats.setError("获取统计失败: " + e.getMessage());
            plugin.getLogger().log(Level.WARNING, "获取 " + playerName + " 统计异常", e);
        }

        return stats;
    }

    /**
     * 将总分钟数格式化为 "X小时Y分钟" 或 "X分钟"
     * @param minutes 总分钟数
     * @return 格式化字符串
     */
    private String formatPlayTime(long minutes) {
        if (minutes < 200) {
            return minutes + "分钟";
        }
        long hours = minutes / 60;
        long mins = minutes % 60;
        if (mins == 0) {
            return hours + "小时";
        }
        return hours + "小时" + mins + "分钟";
    }
}