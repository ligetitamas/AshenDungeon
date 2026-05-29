package me.ltommi.ashenDungeon;

import me.ltommi.ashenDungeon.commands.DungeonCommand;
import org.bukkit.plugin.java.JavaPlugin;

public final class Main extends JavaPlugin {

    private static Main instance;

    private DungeonManager dungeonManager;

    @Override
    public void onEnable() {
        instance = this;

        dungeonManager = new DungeonManager();

        this.getCommand("dungeon").setExecutor(new DungeonCommand(dungeonManager));
    }

    @Override
    public void onDisable() {
        // Plugin shutdown logic
    }

    public static Main getInstance() {
        return instance;
    }

    public DungeonManager getDungeonManager(){
        return dungeonManager;
    }
}
