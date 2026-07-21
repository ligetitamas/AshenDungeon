package me.ltommi.ashenDungeon.listeners;

import me.ltommi.ashenDungeon.Main;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

import java.util.UUID;

public class PlayerJoinListener implements Listener {

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {

        UUID uuid = event.getPlayer().getUniqueId();

        Main.getInstance().getCache().load(uuid);
    }
}
