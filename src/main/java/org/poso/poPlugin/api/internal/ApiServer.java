package org.poso.poPlugin.api.internal;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import io.javalin.Javalin;
import io.javalin.http.ContentType;
import io.javalin.http.HttpStatus;
import io.javalin.json.JavalinJackson;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.poso.poPlugin.core.service.BroadcastService;
import org.poso.poPlugin.core.service.PlayerStatsService;
import org.poso.poPlugin.core.service.SeverStatusService;
import org.poso.poPlugin.model.PlayerStats;
import org.poso.poPlugin.model.ServerStatus;
import org.poso.poPlugin.model.StatusResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ApiServer {

    private static final Logger logger = LoggerFactory.getLogger(ApiServer.class);

    private final SeverStatusService severStatusService;
    private final PlayerStatsService playerStatsService;
    private final int port;
    private Javalin app;
    private final JavaPlugin plugin;
    private final ObjectMapper objectMapper;
    private final BroadcastService broadcastService;

    public ApiServer(SeverStatusService severStatusService, PlayerStatsService playerStatsService, int port, JavaPlugin plugin) {
        this.severStatusService = severStatusService;
        this.playerStatsService = playerStatsService;
        this.port = port;
        this.plugin = plugin;

        this.objectMapper = new ObjectMapper();
        this.objectMapper.enable(SerializationFeature.INDENT_OUTPUT);
        this.broadcastService = new BroadcastService(plugin);
    }

    public void start() {
        app = Javalin.create(config -> {
            // ---- Javalin 5 的 JSON 配置 ----
            // 直接使用 JavalinJackson 包装 ObjectMapper
            config.jsonMapper(new JavalinJackson(objectMapper));

            // ---- Javalin 5 的压缩配置 ----
            // 启用 Gzip 压缩，压缩级别 6（级别范围 1-9）
            config.compression.gzipOnly(6);
            // 或者同时启用 Brotli 和 Gzip（需要引入相应依赖）
            // config.compression.brotliAndGzip(6, 6);

            // 关闭启动 Banner
            config.showJavalinBanner = false;
        });

        // 注册路由
        app.get("/api/status", ctx -> {
            List<ServerStatus> servers = severStatusService.getServerStatus();
            StatusResponse response = new StatusResponse(true, servers);
            ctx.status(HttpStatus.OK);
            ctx.contentType(ContentType.APPLICATION_JSON);
            ctx.json(response);
        });

        app.get("/api/health", ctx -> {
            ctx.status(HttpStatus.OK);
            ctx.result("OK");
        });

        app.get("/api/stats/{playerName}", ctx -> {
            String playerName = ctx.pathParam("playerName");
            // 简单校验，防止空或过长
            if (playerName.trim().isEmpty()) {
                ctx.status(HttpStatus.BAD_REQUEST);
                ctx.result("玩家名称不能为空");
                return;
            }
            // 调用服务
            PlayerStats stats = playerStatsService.getPlayerStats(playerName);
            ctx.status(HttpStatus.OK);
            ctx.contentType(ContentType.APPLICATION_JSON);
            ctx.json(stats);
        });

        // 广播消息（BossBar 方式，兼容所有核心）
        app.post("/api/broadcast", ctx -> {
            try {
                String body = ctx.body();
                JsonNode json = objectMapper.readTree(body);
                String message = json.get("message").asText();

                if (message == null || message.trim().isEmpty()) {
                    ctx.status(HttpStatus.BAD_REQUEST);
                    ctx.result("消息内容不能为空");
                    return;
                }

                broadcastService.sendBroadcast(message);
                ctx.status(HttpStatus.OK);
                ctx.result("广播已发送");

            } catch (Exception e) {
                logger.error("广播 API 异常", e);
                ctx.status(HttpStatus.INTERNAL_SERVER_ERROR);
                ctx.result("广播发送失败: " + e.getMessage());
            }
        });

        // 获取服务器 TPS
        app.get("/api/tps", ctx -> {
            double tps = severStatusService.getTps();
            // 四舍五入保留一位小数
            double roundedTps = Math.round(tps * 10) / 10.0;
            Map<String, Object> result = new HashMap<>();
            result.put("tps", roundedTps);
            ctx.status(HttpStatus.OK);
            ctx.contentType(ContentType.APPLICATION_JSON);
            ctx.json(result);
        });

        app.exception(Exception.class, (e, ctx) -> {
            logger.error("API 请求异常", e);
            StatusResponse response = new StatusResponse(false, e.getMessage());
            ctx.status(HttpStatus.INTERNAL_SERVER_ERROR);
            ctx.contentType(ContentType.APPLICATION_JSON);
            ctx.json(response);
        });

        app.start(port);
        logger.info("HTTP API 服务已启动，端口: {}", port);
    }

    public void stop() {
        if (app != null) {
            app.stop();
            logger.info("HTTP API 服务已停止");
        }
    }
}