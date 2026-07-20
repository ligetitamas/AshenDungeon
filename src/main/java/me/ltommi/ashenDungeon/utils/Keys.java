package me.ltommi.ashenDungeon.utils;

import org.bukkit.NamespacedKey;
import org.bukkit.plugin.java.JavaPlugin;

public final class Keys {

    public static NamespacedKey CLEANUP;

    public static void init(JavaPlugin plugin) {
        CLEANUP = new NamespacedKey(plugin, "cleanup");
    }

    private Keys() {}
}