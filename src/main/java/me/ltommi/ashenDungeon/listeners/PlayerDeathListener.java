package me.ltommi.ashenDungeon.listeners;

import me.ltommi.ashenDungeon.DungeonSession;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;

import java.util.UUID;


public class PlayerDeathListener implements Listener {
    private DungeonSession session;

    public PlayerDeathListener(DungeonSession session){
        this.session = session;
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent event) {
        UUID id = event.getEntity().getUniqueId();
        if(!session.getPlayers().contains(id)) return;

        session.removePlayer(id);
    }
}