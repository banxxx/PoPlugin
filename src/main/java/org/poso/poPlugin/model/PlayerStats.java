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

    // 原有统计字段（保留）
    private int fallDistanceMeters;     // 累计摔落距离（米）[原有，暂保留 int]
    private int villagerTrades;         // 与村民交易次数
    private int chestsOpened;           // 打开箱子次数
    private double damageDealt;         // 造成伤害量（单位：颗心）
    private int fishCaught;             // 捕鱼数

    // ----- 新增字段（用于图片展示） -----
    private boolean online;             // 玩家是否在线
    private String uuidSuffix;          // UUID 后 6 位
    private String playTimeFormatted;   // 格式化后的在线时长

    // ===== 新增统计字段（按分类） =====

    // ----- 探索 (Exploration) -----
    private double walkDistance;          // 步行距离（米）
    private double flyDistance;           // 飞行距离（米）
    private double swimDistance;          // 游泳距离（米）
    private double boatDistance;          // 划船距离（米）
    private double climbDistance;         // 攀爬距离（米）
    private double sprintDistance;        // 疾跑距离（米）
    private double underwaterWalkDistance;// 水下行走距离（米）
    private double minecartDistance;      // 坐矿车移动距离（米）
    private double elytraDistance;        // 鞘翅滑行距离（米）
    private double pigDistance;           // 骑猪移动距离（米）
    private double horseDistance;         // 骑马移动距离（米）
    private double striderDistance;       // 骑炽足兽移动距离（米）

    // ----- 建筑 (Building) -----
    private long blocksMined;             // 破坏方块总数
    private long blocksPlaced;            // 放置方块总数
    private int flowerPotted;             // 盆栽种植数
    private int craftingTableInteractions;// 使用工作台次数

    // ----- 工业 (Industry) -----
    private int hopperInspected;          // 检查/使用漏斗次数
    private int dropperInspected;         // 检查/使用投掷器次数
    private int dispenserInspected;       // 检查/使用发射器次数
    private int anvilInteractions;        // 使用铁砧次数
    private int furnaceInteractions;      // 使用熔炉次数
    private int blastFurnaceInteractions; // 使用高炉次数
    private int brewingStandInteractions; // 使用酿造台次数
    private int stonecutterInteractions;  // 使用切石机次数
    private long itemsCrafted;            // 物品合成总数

    // ----- 战斗 (Combat) -----
    private double damageTaken;           // 承受伤害量（颗心）
    private double damageAbsorbed;        // 吸收伤害量（颗心）

    // ----- 社交 (Social) -----
    private int sleepInBed;               // 床上入眠次数
    private int talkToVillager;           // 与村民交谈次数

    // ----- 养老 (Leisure) -----
    private int jukeboxPlayed;            // 播放唱片次数
    private int animalsBred;              // 繁殖动物次数
    private int noteBlockPlayed;          // 播放音符盒次数
    private int noteBlockTuned;           // 音符盒调音次数
    private int bellRing;                 // 鸣钟次数

    private String error;               // 错误信息（成功时为 null）

    // ----- 构造方法 -----

    public PlayerStats() {}

    public PlayerStats(String playerName) {
        this.playerName = playerName;
    }

    // ----- Getter / Setter （原有 + 新增） -----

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

    // ----- 新增 Getter/Setter -----

    // 探索
    public double getWalkDistance() { return walkDistance; }
    public void setWalkDistance(double walkDistance) { this.walkDistance = walkDistance; }
    public double getFlyDistance() { return flyDistance; }
    public void setFlyDistance(double flyDistance) { this.flyDistance = flyDistance; }
    public double getSwimDistance() { return swimDistance; }
    public void setSwimDistance(double swimDistance) { this.swimDistance = swimDistance; }
    public double getBoatDistance() { return boatDistance; }
    public void setBoatDistance(double boatDistance) { this.boatDistance = boatDistance; }
    public double getClimbDistance() { return climbDistance; }
    public void setClimbDistance(double climbDistance) { this.climbDistance = climbDistance; }
    public double getSprintDistance() { return sprintDistance; }
    public void setSprintDistance(double sprintDistance) { this.sprintDistance = sprintDistance; }
    public double getUnderwaterWalkDistance() { return underwaterWalkDistance; }
    public void setUnderwaterWalkDistance(double underwaterWalkDistance) { this.underwaterWalkDistance = underwaterWalkDistance; }
    public double getMinecartDistance() { return minecartDistance; }
    public void setMinecartDistance(double minecartDistance) { this.minecartDistance = minecartDistance; }
    public double getElytraDistance() { return elytraDistance; }
    public void setElytraDistance(double elytraDistance) { this.elytraDistance = elytraDistance; }
    public double getPigDistance() { return pigDistance; }
    public void setPigDistance(double pigDistance) { this.pigDistance = pigDistance; }
    public double getHorseDistance() { return horseDistance; }
    public void setHorseDistance(double horseDistance) { this.horseDistance = horseDistance; }
    public double getStriderDistance() { return striderDistance; }
    public void setStriderDistance(double striderDistance) { this.striderDistance = striderDistance; }

    // 建筑
    public long getBlocksMined() { return blocksMined; }
    public void setBlocksMined(long blocksMined) { this.blocksMined = blocksMined; }
    public long getBlocksPlaced() { return blocksPlaced; }
    public void setBlocksPlaced(long blocksPlaced) { this.blocksPlaced = blocksPlaced; }
    public int getFlowerPotted() { return flowerPotted; }
    public void setFlowerPotted(int flowerPotted) { this.flowerPotted = flowerPotted; }
    public int getCraftingTableInteractions() { return craftingTableInteractions; }
    public void setCraftingTableInteractions(int craftingTableInteractions) { this.craftingTableInteractions = craftingTableInteractions; }

    // 工业
    public int getHopperInspected() { return hopperInspected; }
    public void setHopperInspected(int hopperInspected) { this.hopperInspected = hopperInspected; }
    public int getDropperInspected() { return dropperInspected; }
    public void setDropperInspected(int dropperInspected) { this.dropperInspected = dropperInspected; }
    public int getDispenserInspected() { return dispenserInspected; }
    public void setDispenserInspected(int dispenserInspected) { this.dispenserInspected = dispenserInspected; }
    public int getAnvilInteractions() { return anvilInteractions; }
    public void setAnvilInteractions(int anvilInteractions) { this.anvilInteractions = anvilInteractions; }
    public int getFurnaceInteractions() { return furnaceInteractions; }
    public void setFurnaceInteractions(int furnaceInteractions) { this.furnaceInteractions = furnaceInteractions; }
    public int getBlastFurnaceInteractions() { return blastFurnaceInteractions; }
    public void setBlastFurnaceInteractions(int blastFurnaceInteractions) { this.blastFurnaceInteractions = blastFurnaceInteractions; }
    public int getBrewingStandInteractions() { return brewingStandInteractions; }
    public void setBrewingStandInteractions(int brewingStandInteractions) { this.brewingStandInteractions = brewingStandInteractions; }
    public int getStonecutterInteractions() { return stonecutterInteractions; }
    public void setStonecutterInteractions(int stonecutterInteractions) { this.stonecutterInteractions = stonecutterInteractions; }
    public long getItemsCrafted() { return itemsCrafted; }
    public void setItemsCrafted(long itemsCrafted) { this.itemsCrafted = itemsCrafted; }

    // 战斗
    public double getDamageTaken() { return damageTaken; }
    public void setDamageTaken(double damageTaken) { this.damageTaken = damageTaken; }
    public double getDamageAbsorbed() { return damageAbsorbed; }
    public void setDamageAbsorbed(double damageAbsorbed) { this.damageAbsorbed = damageAbsorbed; }

    // 社交
    public int getSleepInBed() { return sleepInBed; }
    public void setSleepInBed(int sleepInBed) { this.sleepInBed = sleepInBed; }
    public int getTalkToVillager() { return talkToVillager; }
    public void setTalkToVillager(int talkToVillager) { this.talkToVillager = talkToVillager; }

    // 养老
    public int getJukeboxPlayed() { return jukeboxPlayed; }
    public void setJukeboxPlayed(int jukeboxPlayed) { this.jukeboxPlayed = jukeboxPlayed; }
    public int getAnimalsBred() { return animalsBred; }
    public void setAnimalsBred(int animalsBred) { this.animalsBred = animalsBred; }
    public int getNoteBlockPlayed() { return noteBlockPlayed; }
    public void setNoteBlockPlayed(int noteBlockPlayed) { this.noteBlockPlayed = noteBlockPlayed; }
    public int getNoteBlockTuned() { return noteBlockTuned; }
    public void setNoteBlockTuned(int noteBlockTuned) { this.noteBlockTuned = noteBlockTuned; }
    public int getBellRing() { return bellRing; }
    public void setBellRing(int bellRing) { this.bellRing = bellRing; }
}