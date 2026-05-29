package me.ltommi.ashenDungeon.utils;

import org.bukkit.Location;

public class MobSpawn {

    private final String mobId;
    private final Location location;

    public MobSpawn(String mobId, Location location) {
        this.mobId = mobId;
        this.location = location;
    }

    public String getMobId() {
        return mobId;
    }

    public Location getLocation() {
        return location;
    }
}
