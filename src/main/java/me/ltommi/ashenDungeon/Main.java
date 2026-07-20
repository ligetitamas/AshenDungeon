package me.ltommi.ashenDungeon;

import me.ltommi.ashenDungeon.commands.DungeonCommand;
import me.ltommi.ashenDungeon.listeners.MobDeathListener;
import me.ltommi.ashenDungeon.listeners.PlayerDeathListener;
import me.ltommi.ashenDungeon.listeners.PlayerQuitListener;
import me.ltommi.ashenDungeon.utils.Keys;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.plugin.java.JavaPlugin;

public final class Main extends JavaPlugin {
    private static Main instance;

    private DungeonSession session;

    @Override
    public void onEnable() {

        Keys.init(this);

        saveDefaultConfig();
        instance = this;

        session = new DungeonSession();

        this.getCommand("dungeon").setExecutor(new DungeonCommand(session));

        Bukkit.getPluginManager().registerEvents(new MobDeathListener(session),this);
        Bukkit.getPluginManager().registerEvents(new PlayerDeathListener(session),this);
        Bukkit.getPluginManager().registerEvents(new PlayerQuitListener(session),this);
    }

    @Override
    public void onDisable() {
        session.reset();

    }

    public static Main getInstance() {
        return instance;
    }

    public DungeonSession getDungeonSession(){
        return session;
    }
}
