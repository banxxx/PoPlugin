package org.poso.poPlugin.model;

import java.util.UUID;

/**
 * .
 *
 * @author : Ban
 * @version : 1.0
 * @createTime: 2026-08-04  01:06
 * @since : 1.0
 */

public class PlayerInfo {

    private String name;
    private String uuid;

    public PlayerInfo() {
    }

    public PlayerInfo(String name, UUID uuid) {
        this.name = name;
        this.uuid = uuid != null ? uuid.toString() : null;
    }

    public PlayerInfo(String name, String uuid) {
        this.name = name;
        this.uuid = uuid;
    }

    // ----- Getter / Setter -----

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getUuid() {
        return uuid;
    }

    public void setUuid(String uuid) {
        this.uuid = uuid;
    }

}
