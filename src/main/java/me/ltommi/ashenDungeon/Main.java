package me.ltommi.ashenDungeon;

import me.ltommi.ashenCore.AshenCore;
import me.ltommi.ashenCore.modules.ConfigManager;
import me.ltommi.ashenCore.modules.DatabaseManager;
import me.ltommi.ashenDungeon.commands.DungeonCommand;
import me.ltommi.ashenDungeon.commands.tabcomplete.DungeonTabCompleter;
import me.ltommi.ashenDungeon.listeners.MobDeathListener;
import me.ltommi.ashenDungeon.listeners.PlayerDeathListener;
import me.ltommi.ashenDungeon.listeners.PlayerJoinListener;
import me.ltommi.ashenDungeon.listeners.PlayerQuitListener;
import me.ltommi.ashenDungeon.placeholder.AshenDungeonExpansion;
import me.ltommi.ashenDungeon.utils.Keys;

import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public final class Main extends JavaPlugin {
    private static Main instance;

    private DungeonSession session;
    private DatabaseManager db;
    private ConfigManager configManager;
    private PlayerDataCache cache;

    @Override
    public void onEnable() {

        Keys.init(this);

        saveDefaultConfig();
        instance = this;

        session = new DungeonSession();
        configManager = new ConfigManager(this);

        db = AshenCore.getInstance().getDatabase();

        db.execute("""
            CREATE TABLE IF NOT EXISTS ashenDungeon_player_data (
            uuid VARCHAR(36) PRIMARY KEY,
            completed_dungeons INT DEFAULT 0
            )
        """);

        cache = new PlayerDataCache(db);

        if (Bukkit.getPluginManager().isPluginEnabled("PlaceholderAPI")) { //
            new AshenDungeonExpansion().register();
        }

        this.getCommand("dungeon").setExecutor(new DungeonCommand(session));
        this.getCommand("dungeon").setTabCompleter(new DungeonTabCompleter());

        Bukkit.getPluginManager().registerEvents(new MobDeathListener(session),this);
        Bukkit.getPluginManager().registerEvents(new PlayerDeathListener(session),this);
        Bukkit.getPluginManager().registerEvents(new PlayerQuitListener(session),this);
        Bukkit.getPluginManager().registerEvents(new PlayerJoinListener(),this);

        cache.loadAll();
    }

    @Override
    public void onDisable() {
        session.reset();
        cache.saveAll();
    }

    public static Main getInstance() {
        return instance;
    }

    public DungeonSession getDungeonSession(){
        return session;
    }

    public DatabaseManager getDb(){
        return db;
    }

    public ConfigManager getConfigManager(){
        return configManager;
    }

    public PlayerDataCache getCache(){
        return cache;
    }
}
