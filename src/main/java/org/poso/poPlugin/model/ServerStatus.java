package org.poso.poPlugin.model;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.ArrayList;
import java.util.List;

/**
 * .
 *
 * @author : Ban
 * @version : 1.0
 * @createTime: 2026-08-04  01:07
 * @since : 1.0
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ServerStatus {

    private int online;
    private int max;
    private double tps;
    private String version;
    private double latency;
    private String error;
    private List<PlayerInfo> players;

    public ServerStatus() {
        this.players = new ArrayList<>();
    }

    // ----- Getter / Setter -----

    public int getOnline() {
        return online;
    }

    public void setOnline(int online) {
        this.online = online;
    }

    public int getMax() {
        return max;
    }

    public void setMax(int max) {
        this.max = max;
    }

    public double getTps() {
        return tps;
    }

    public void setTps(double tps) {
        this.tps = tps;
    }

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    public double getLatency() {
        return latency;
    }

    public void setLatency(double latency) {
        this.latency = latency;
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }

    public List<PlayerInfo> getPlayers() {
        return players;
    }

    public void setPlayers(List<PlayerInfo> players) {
        this.players = players;
    }

    public void addPlayer(PlayerInfo player) {
        this.players.add(player);
    }
}
