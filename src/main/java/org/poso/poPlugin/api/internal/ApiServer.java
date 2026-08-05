package org.poso.poPlugin.api.internal;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import io.javalin.Javalin;
import io.javalin.http.ContentType;
import io.javalin.http.HttpStatus;
import io.javalin.json.JavalinJackson;
import org.poso.poPlugin.core.service.PlayerStatsService;
import org.poso.poPlugin.core.service.SeverStatusService;
import org.poso.poPlugin.model.PlayerStats;
import org.poso.poPlugin.model.ServerStatus;
import org.poso.poPlugin.model.StatusResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

public class ApiServer {

    private static final Logger logger = LoggerFactory.getLogger(ApiServer.class);

    private final SeverStatusService severStatusService;
    private final PlayerStatsService playerStatsService;
    private final int port;
    private Javalin app;
    private final ObjectMapper objectMapper;

    public ApiServer(SeverStatusService severStatusService, PlayerStatsService playerStatsService, int port) {
        this.severStatusService = severStatusService;
        this.playerStatsService = playerStatsService;
        this.port = port;

        this.objectMapper = new ObjectMapper();
        this.objectMapper.enable(SerializationFeature.INDENT_OUTPUT);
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