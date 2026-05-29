package me.ltommi.ashenDungeon;

import org.bukkit.Bukkit;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.Plugin;

public class ConfigLoader {
    public static YamlConfiguration load(){
        Plugin plugin = Bukkit.getPluginManager().getPlugin("AshenDungeon");

        return (YamlConfiguration) plugin.getConfig();
    }
}
