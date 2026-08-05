package org.poso.poPlugin.model;

import java.util.List;

/**
 * .
 *
 * @author : Ban
 * @version : 1.0
 * @createTime: 2026-08-04  01:08
 * @since : 1.0
 */

public class StatusResponse {

    private boolean success;
    private long timestamp;
    private List<ServerStatus> servers;
    private String error;

    public StatusResponse() {
        this.timestamp = System.currentTimeMillis() / 1000;
    }

    public StatusResponse(boolean success, List<ServerStatus> servers) {
        this();
        this.success = success;
        this.servers = servers;
    }

    public StatusResponse(boolean success, String error) {
        this();
        this.success = success;
        this.error = error;
    }

    // ----- Getter / Setter -----

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    public List<ServerStatus> getServers() {
        return servers;
    }

    public void setServers(List<ServerStatus> servers) {
        this.servers = servers;
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }
}
