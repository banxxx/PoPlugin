package org.poso.poPlugin.core.service;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.jspecify.annotations.NonNull;
import org.poso.poPlugin.PoPlugin;
import org.poso.poPlugin.core.config.ConfigManager;
import org.poso.poPlugin.model.PlayerInfo;
import org.poso.poPlugin.model.ServerStatus;
import org.poso.poPlugin.utils.VersionHelper;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import java.util.logging.Level;

/**
 * 服务器状态查询服务.
 *
 * @author : Ban
 * @version : 1.0
 * @createTime: 2026-08-04  01:08
 * @since : 1.0
 */
public class SeverStatusService {

    private final JavaPlugin plugin;
    private final ConfigManager configManager;

    // 缓存
    private List<ServerStatus> cachedStatus;
    private long cacheTimestamp = 0;

    // 超时阈值（毫秒）
    private static final long TASK_TIMEOUT_MS = 3000;          // 等待主线程任务的最大时间

    public SeverStatusService(JavaPlugin plugin) {
        this.plugin = plugin;
        this.configManager = PoPlugin.getInstance().getConfigManager();
    }

    public List<ServerStatus> getServerStatus() {
        int ttl = configManager.getCacheTtl();
        if (ttl > 0 && cachedStatus != null && System.currentTimeMillis() - cacheTimestamp < ttl * 1000L) {
            return cachedStatus;
        }

        ServerStatus status = queryCurrentServer();
        List<ServerStatus> result = Collections.singletonList(status);

        cachedStatus = result;
        cacheTimestamp = System.currentTimeMillis();

        return result;
    }

    /**
     * 查询当前服务器数据（线程安全 + 超时保护）
     * 所有 Bukkit API 调用都在主线程执行，并带有超时回退机制
     */
    private ServerStatus queryCurrentServer() {
        CountDownLatch latch = new CountDownLatch(1);
        AtomicReference<ServerStatus> statusRef = new AtomicReference<>();
        AtomicReference<Throwable> throwableRef = new AtomicReference<>();

        Bukkit.getScheduler().runTask(plugin, () -> {
            try {
                ServerStatus status = getStatus();
                statusRef.set(status);

            } catch (Throwable t) { // 捕获所有错误（包括 Error）
                throwableRef.set(t);
                plugin.getLogger().log(Level.SEVERE, "查询服务器状态时发生未预期错误", t);
            } finally {
                // 如果 statusRef 仍为 null，则设置一个错误状态（防止返回 null）
                if (statusRef.get() == null && throwableRef.get() == null) {
                    ServerStatus errorStatus = new ServerStatus();
                    errorStatus.setError("未知错误，无法获取服务器状态");
                    statusRef.set(errorStatus);
                }
                latch.countDown();
            }
        });

        try {
            // 等待主线程任务完成，最多等待 TASK_TIMEOUT_MS 毫秒
            if (latch.await(TASK_TIMEOUT_MS, TimeUnit.MILLISECONDS)) {
                if (throwableRef.get() != null) {
                    throw new RuntimeException(throwableRef.get());
                }
                return statusRef.get(); // 此时 guaranteed non-null
            } else {
                // 超时未完成，返回部分数据
                plugin.getLogger().log(Level.WARNING, "查询服务器状态超时（" + TASK_TIMEOUT_MS + "ms），返回部分数据");
                ServerStatus timeoutStatus = new ServerStatus();
                timeoutStatus.setError("查询超时，请稍后再试");
                return timeoutStatus;
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("等待主线程任务被中断", e);
        } catch (Exception e) {
            plugin.getLogger().log(Level.SEVERE, "查询服务器状态异常", e);
            ServerStatus errorStatus = new ServerStatus();
            errorStatus.setError("查询失败: " + e.getMessage());
            return errorStatus;
        }
    }

    private @NonNull ServerStatus getStatus() {
        ServerStatus status = new ServerStatus();

        Collection<? extends Player> onlinePlayers = Bukkit.getOnlinePlayers();

        // 基础信息（这些操作很快）
        status.setOnline(onlinePlayers.size());
        status.setMax(Bukkit.getMaxPlayers());
        // 使用 VersionHelper 获取简洁的版本号
        status.setVersion(VersionHelper.getFullDisplayVersion());
        status.setLatency(0);
        status.setTps(Math.round(getTps()));

        // 构建玩家列表（仅包含名称和 UUID）
        for (Player player : onlinePlayers) {
            PlayerInfo info = new PlayerInfo(
                    player.getName(),
                    player.getUniqueId()
            );
            status.addPlayer(info);
        }

        status.setError(null);
        return status;
    }

    /**
     * 获取服务器 TPS（兼容 Paper 1.21.4+ 与旧版本）
     */
    private double getTps() {
        try {
            // 尝试 Paper 的 getTPS()
            return Bukkit.getServer().getTPS()[0];
        } catch (NoSuchMethodError | AbstractMethodError e1) {
            // 反射回退
            try {
                Object server = Bukkit.getServer();
                java.lang.reflect.Method method = server.getClass().getMethod("getTPS");
                double[] tpsArray = (double[]) method.invoke(server);
                if (tpsArray != null && tpsArray.length > 0) {
                    return tpsArray[0];
                }
            } catch (NoSuchMethodException e2) {
                try {
                    Object server = Bukkit.getServer();
                    java.lang.reflect.Method getServer = server.getClass().getMethod("getServer");
                    Object mcServer = getServer.invoke(server);
                    java.lang.reflect.Field recentTps = mcServer.getClass().getField("recentTps");
                    double[] tpsArray = (double[]) recentTps.get(mcServer);
                    if (tpsArray != null && tpsArray.length > 0) {
                        return tpsArray[0];
                    }
                } catch (Exception e3) {
                    plugin.getLogger().log(Level.WARNING, "无法获取 TPS，使用默认值 20.0");
                    return 20.0;
                }
            } catch (Exception e) {
                plugin.getLogger().log(Level.WARNING, "反射获取 TPS 失败", e);
                return 20.0;
            }
            return 20.0;
        }
    }

    /**
     * 强制刷新缓存
     */
    public void refreshCache() {
        cachedStatus = null;
        cacheTimestamp = 0;
    }
}