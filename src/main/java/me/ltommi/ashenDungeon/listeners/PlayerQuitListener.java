package me.ltommi.ashenDungeon.listeners;

import me.ltommi.ashenDungeon.DungeonSession;
import me.ltommi.ashenDungeon.Main;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.UUID;

public class PlayerQuitListener implements Listener {

    private final Main plugin;

    public PlayerQuitListener(Main plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        UUID uuid = event.getPlayer().getUniqueId();

        DungeonSession session = plugin.getDungeonManager().getSession();

        session.removePlayer(uuid);
    }
}