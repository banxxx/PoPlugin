package org.poso.poPlugin.model;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * 玩家统计数据 DTO.
 *
 * @author : Ban
 * @version : 1.0
 * @createTime: 2026-08-04  17:27
 * @since : 1.0
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class PlayerStats {

    private String playerName;
    private long totalPlayTimeMinutes;   // 总在线时长（分钟）
    private int deaths;                 // 死亡次数
    private int mobKills;               // 击杀怪物数
    private int playerKills;            // 击杀玩家数
    private int jumps;                  // 跳跃次数

    // 新增统计字段
    private int fallDistanceMeters;     // 累计摔落距离（米）
    private int villagerTrades;         // 与村民交易次数
    private int chestsOpened;           // 打开箱子次数
    private double damageDealt;            // 造成伤害量（单位：伤害值，1点=半颗心）
    private int fishCaught;             // 捕鱼数

    // ----- 新增字段（用于图片展示） -----
    private boolean online;             // 玩家是否在线
    private String uuidSuffix;          // UUID 后 6 位（用于显示）
    private String playTimeFormatted;   // 格式化后的在线时长（如 "3小时20分钟"）

    private String error;               // 错误信息（成功时为 null）

    // ----- 构造方法 -----

    public PlayerStats() {}

    public PlayerStats(String playerName) {
        this.playerName = playerName;
    }

    // ----- Getter / Setter -----

    public String getPlayerName() {
        return playerName;
    }

    public void setPlayerName(String playerName) {
        this.playerName = playerName;
    }

    public long getTotalPlayTimeMinutes() {
        return totalPlayTimeMinutes;
    }

    public void setTotalPlayTimeMinutes(long totalPlayTimeMinutes) {
        this.totalPlayTimeMinutes = totalPlayTimeMinutes;
    }

    public int getDeaths() {
        return deaths;
    }

    public void setDeaths(int deaths) {
        this.deaths = deaths;
    }

    public int getMobKills() {
        return mobKills;
    }

    public void setMobKills(int mobKills) {
        this.mobKills = mobKills;
    }

    public int getPlayerKills() {
        return playerKills;
    }

    public void setPlayerKills(int playerKills) {
        this.playerKills = playerKills;
    }

    public int getJumps() {
        return jumps;
    }

    public void setJumps(int jumps) {
        this.jumps = jumps;
    }

    public int getFallDistanceMeters() {
        return fallDistanceMeters;
    }

    public void setFallDistanceMeters(int fallDistanceMeters) {
        this.fallDistanceMeters = fallDistanceMeters;
    }

    public int getVillagerTrades() {
        return villagerTrades;
    }

    public void setVillagerTrades(int villagerTrades) {
        this.villagerTrades = villagerTrades;
    }

    public int getChestsOpened() {
        return chestsOpened;
    }

    public void setChestsOpened(int chestsOpened) {
        this.chestsOpened = chestsOpened;
    }

    public double getDamageDealt() {
        return damageDealt;
    }

    public void setDamageDealt(double damageDealt) {
        this.damageDealt = damageDealt;
    }

    public int getFishCaught() {
        return fishCaught;
    }

    public void setFishCaught(int fishCaught) {
        this.fishCaught = fishCaught;
    }

    public boolean isOnline() {
        return online;
    }

    public void setOnline(boolean online) {
        this.online = online;
    }

    public String getUuidSuffix() {
        return uuidSuffix;
    }

    public void setUuidSuffix(String uuidSuffix) {
        this.uuidSuffix = uuidSuffix;
    }

    public String getPlayTimeFormatted() {
        return playTimeFormatted;
    }

    public void setPlayTimeFormatted(String playTimeFormatted) {
        this.playTimeFormatted = playTimeFormatted;
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }
}