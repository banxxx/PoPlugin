package org.poso.poPlugin.core.service;

import org.bukkit.Bukkit;
import org.bukkit.Material;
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
            // ==================== 基础统计 ====================
            // 总在线时长（游戏刻 → 分钟）
            int ticks = offlinePlayer.getStatistic(Statistic.TOTAL_WORLD_TIME);
            long minutes = ticks / (20 * 60);
            stats.setTotalPlayTimeMinutes(minutes);
            stats.setPlayTimeFormatted(formatPlayTime(minutes));

            // 死亡、击杀、跳跃等
            stats.setDeaths(offlinePlayer.getStatistic(Statistic.DEATHS));
            stats.setMobKills(offlinePlayer.getStatistic(Statistic.MOB_KILLS));
            stats.setPlayerKills(offlinePlayer.getStatistic(Statistic.PLAYER_KILLS));
            stats.setJumps(offlinePlayer.getStatistic(Statistic.JUMP));

            // 原有扩展统计
            int fallCm = offlinePlayer.getStatistic(Statistic.FALL_ONE_CM);
            stats.setFallDistanceMeters(fallCm / 100);
            stats.setVillagerTrades(offlinePlayer.getStatistic(Statistic.TRADED_WITH_VILLAGER));
            stats.setChestsOpened(offlinePlayer.getStatistic(Statistic.CHEST_OPENED));
            double damageHearts = offlinePlayer.getStatistic(Statistic.DAMAGE_DEALT) / 10.0;
            stats.setDamageDealt(damageHearts);
            stats.setFishCaught(offlinePlayer.getStatistic(Statistic.FISH_CAUGHT));

            // ==================== 探索 (Exploration) ====================
            // 所有距离统计单位为厘米 → 转换为米
            stats.setWalkDistance(offlinePlayer.getStatistic(Statistic.WALK_ONE_CM) / 100.0);
            stats.setFlyDistance(offlinePlayer.getStatistic(Statistic.FLY_ONE_CM) / 100.0);
            stats.setSwimDistance(offlinePlayer.getStatistic(Statistic.SWIM_ONE_CM) / 100.0);
            stats.setBoatDistance(offlinePlayer.getStatistic(Statistic.BOAT_ONE_CM) / 100.0);
            stats.setClimbDistance(offlinePlayer.getStatistic(Statistic.CLIMB_ONE_CM) / 100.0);
            stats.setSprintDistance(offlinePlayer.getStatistic(Statistic.SPRINT_ONE_CM) / 100.0);
            stats.setUnderwaterWalkDistance(offlinePlayer.getStatistic(Statistic.WALK_UNDER_WATER_ONE_CM) / 100.0);
            stats.setMinecartDistance(offlinePlayer.getStatistic(Statistic.MINECART_ONE_CM) / 100.0);
            stats.setElytraDistance(offlinePlayer.getStatistic(Statistic.AVIATE_ONE_CM) / 100.0);
            stats.setPigDistance(offlinePlayer.getStatistic(Statistic.PIG_ONE_CM) / 100.0);
            stats.setHorseDistance(offlinePlayer.getStatistic(Statistic.HORSE_ONE_CM) / 100.0);
            stats.setStriderDistance(offlinePlayer.getStatistic(Statistic.STRIDER_ONE_CM) / 100.0);

            // ==================== 建筑 (Building) ====================
            // 破坏/放置方块需遍历所有方块材质累加
            stats.setBlocksMined(getTotalStatistic(offlinePlayer, Statistic.MINE_BLOCK, true));
            stats.setBlocksPlaced(getTotalStatistic(offlinePlayer, Statistic.USE_ITEM, true));
            stats.setFlowerPotted(offlinePlayer.getStatistic(Statistic.FLOWER_POTTED));
            stats.setCraftingTableInteractions(offlinePlayer.getStatistic(Statistic.CRAFTING_TABLE_INTERACTION));

            // ==================== 工业 (Industry) ====================
            stats.setHopperInspected(offlinePlayer.getStatistic(Statistic.HOPPER_INSPECTED));
            stats.setDropperInspected(offlinePlayer.getStatistic(Statistic.DROPPER_INSPECTED));
            stats.setDispenserInspected(offlinePlayer.getStatistic(Statistic.DISPENSER_INSPECTED));
            stats.setAnvilInteractions(offlinePlayer.getStatistic(Statistic.INTERACT_WITH_ANVIL));
            stats.setFurnaceInteractions(offlinePlayer.getStatistic(Statistic.FURNACE_INTERACTION));
            stats.setBlastFurnaceInteractions(offlinePlayer.getStatistic(Statistic.INTERACT_WITH_BLAST_FURNACE));
            stats.setBrewingStandInteractions(offlinePlayer.getStatistic(Statistic.BREWINGSTAND_INTERACTION));
            stats.setStonecutterInteractions(offlinePlayer.getStatistic(Statistic.INTERACT_WITH_STONECUTTER));
            stats.setItemsCrafted(getTotalStatistic(offlinePlayer, Statistic.CRAFT_ITEM, false));

            // ==================== 战斗 (Combat) ====================
            // 伤害统计除以 10 转换为颗心
            stats.setDamageTaken(offlinePlayer.getStatistic(Statistic.DAMAGE_TAKEN) / 10.0);
            stats.setDamageAbsorbed(offlinePlayer.getStatistic(Statistic.DAMAGE_ABSORBED) / 10.0);

            // ==================== 社交 (Social) ====================
            stats.setSleepInBed(offlinePlayer.getStatistic(Statistic.SLEEP_IN_BED));
            stats.setTalkToVillager(offlinePlayer.getStatistic(Statistic.TALKED_TO_VILLAGER));

            // ==================== 养老 (Leisure) ====================
            // 注意：播放唱片使用 RECORD_PLAYED（而非 JUKEBOX_PLAYED）
            stats.setJukeboxPlayed(offlinePlayer.getStatistic(Statistic.RECORD_PLAYED));
            stats.setAnimalsBred(offlinePlayer.getStatistic(Statistic.ANIMALS_BRED));
            stats.setNoteBlockPlayed(offlinePlayer.getStatistic(Statistic.NOTEBLOCK_PLAYED));
            stats.setNoteBlockTuned(offlinePlayer.getStatistic(Statistic.NOTEBLOCK_TUNED));
            stats.setBellRing(offlinePlayer.getStatistic(Statistic.BELL_RING));

            stats.setError(null);

        } catch (IllegalArgumentException e) {
            stats.setError("获取统计失败: " + e.getMessage());
            plugin.getLogger().log(Level.WARNING, "获取 " + playerName + " 统计时出现参数异常", e);
        } catch (Exception e) {
            stats.setError("获取统计失败: " + e.getMessage());
            plugin.getLogger().log(Level.WARNING, "获取 " + playerName + " 统计异常", e);
        }

        return stats;
    }

    /**
     * 获取需要遍历 Material 的统计项总数（如破坏方块、放置方块、合成物品）
     *
     * @param player  玩家对象
     * @param stat    统计类型（MINE_BLOCK / USE_ITEM / CRAFT_ITEM）
     * @param onlyBlocks 是否只统计方块（true 仅统计 Material.isBlock() 为 true 的材质）
     * @return 总数值
     */
    private long getTotalStatistic(OfflinePlayer player, Statistic stat, boolean onlyBlocks) {
        long total = 0;
        for (Material material : Material.values()) {
            if (onlyBlocks && !material.isBlock()) {
                continue;
            }
            try {
                // 某些统计项可能不支持所有材质，捕获异常跳过
                total += player.getStatistic(stat, material);
            } catch (Exception ignored) {
                // 忽略不支持的材质
            }
        }
        return total;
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