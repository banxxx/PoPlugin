package org.poso.poPlugin.utils;

import org.bukkit.Bukkit;

import java.lang.reflect.Method;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Minecraft 版本与服务器软件名称处理工具。
 * 自动检测服务端核心类型（Paper / Spigot / Purpur 等），返回 "Paper 1.20.1" 格式的显示版本。
 */
public class VersionHelper {

    /**
     * 获取完整的显示版本，如 "Paper 1.20.1" 或 "Spigot 26.2"。
     *
     * @return 格式化的版本字符串，若无法识别则返回 "未知版本"
     */
    public static String getFullDisplayVersion() {
        String software = detectServerSoftware();
        String version = getCleanMinecraftVersion();
        if (software == null || software.isEmpty()) {
            return version;
        }
        return software + " " + version;
    }

    /**
     * 检测当前服务端核心类型。
     *
     * @return 软件名称（如 "Paper", "Spigot", "Purpur", 或 null）
     */
    private static String detectServerSoftware() {
        // 1. 尝试通过类存在性检测
        try {
            Class.forName("com.destroystokyo.paper.PaperConfig");
            return "Paper";
        } catch (ClassNotFoundException ignored) {
        }

        try {
            Class.forName("org.spigotmc.SpigotConfig");
            return "Spigot";
        } catch (ClassNotFoundException ignored) {
        }

        try {
            Class.forName("org.purpurmc.purpur.PurpurConfig");
            return "Purpur";
        } catch (ClassNotFoundException ignored) {
        }

        // 2. 通过 Bukkit.getVersion() 字符串检测（备选）
        String versionStr = Bukkit.getVersion();
        if (versionStr != null) {
            if (versionStr.contains("Paper")) {
                return "Paper";
            }
            if (versionStr.contains("Purpur")) {
                return "Purpur";
            }
            if (versionStr.contains("Spigot")) {
                return "Spigot";
            }
            if (versionStr.contains("CraftBukkit")) {
                return "CraftBukkit";
            }
        }

        // 无法识别
        return null;
    }

    /**
     * 获取简洁的 Minecraft 版本号（如 "1.20.1" 或 "26.2"）。
     * 优先使用 Paper API，若不支持则回退到 Spigot 的 getBukkitVersion()，
     * 最终回退到从 getVersion() 中正则提取。
     *
     * @return 简洁的版本字符串，若无法获取则返回 "未知版本"
     */
    public static String getCleanMinecraftVersion() {
        // 1. 尝试 Paper 的方法（静态方法 Bukkit.getMinecraftVersion()）
        try {
            Method method = Bukkit.class.getMethod("getMinecraftVersion");
            String result = (String) method.invoke(null);
            if (result != null && !result.isEmpty()) {
                return result;
            }
        } catch (Exception ignored) {
            // 方法不存在（非 Paper 核心），忽略
        }

        // 2. 回退到 Spigot 的 getBukkitVersion()
        try {
            String bukkitVersion = Bukkit.getBukkitVersion();
            if (bukkitVersion != null && !bukkitVersion.isEmpty()) {
                int dashIndex = bukkitVersion.indexOf('-');
                if (dashIndex > 0) {
                    return bukkitVersion.substring(0, dashIndex);
                } else {
                    return bukkitVersion;
                }
            }
        } catch (Exception ignored) {
        }

        // 3. 最终回退：从 Bukkit.getVersion() 中正则提取 (MC: X.X.X) 或直接数字
        try {
            String fullVersion = Bukkit.getVersion();
            Pattern pattern = Pattern.compile("MC:\\s*([\\d.]+)");
            Matcher matcher = pattern.matcher(fullVersion);
            if (matcher.find()) {
                return matcher.group(1);
            }
            pattern = Pattern.compile("\\b(\\d+\\.\\d+(\\.\\d+)?)\\b");
            matcher = pattern.matcher(fullVersion);
            if (matcher.find()) {
                return matcher.group(1);
            }
        } catch (Exception ignored) {
        }

        return "未知版本";
    }
}