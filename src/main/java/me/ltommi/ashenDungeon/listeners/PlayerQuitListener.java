package me.ltommi.ashenDungeon.listeners;

import me.ltommi.ashenDungeon.DungeonSession;
import me.ltommi.ashenDungeon.Main;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.UUID;

public class PlayerQuitListener implements Listener {

    private final DungeonSession session;

    public PlayerQuitListener(DungeonSession session) {
        this.session = session;
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        UUID uuid = event.getPlayer().getUniqueId();

        session.removePlayer(uuid);

        Main.getInstance().getCache().save(uuid);
    }
}