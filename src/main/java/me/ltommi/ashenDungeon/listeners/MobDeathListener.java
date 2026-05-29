package me.ltommi.ashenDungeon.listeners;

import io.lumine.mythic.bukkit.events.MythicMobDeathEvent;
import me.ltommi.ashenDungeon.DungeonRun;
import me.ltommi.ashenDungeon.DungeonSession;
import org.bukkit.Bukkit;
import org.bukkit.entity.Mob;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

import java.util.UUID;

public class MobDeathListener implements Listener {
    private DungeonSession session;

    public MobDeathListener(DungeonSession session){
        this.session = session;
    }

    @EventHandler
    public void onMobDeath(MythicMobDeathEvent event) {
        if (session.getRun() == null) return;

        UUID id = event.getEntity().getUniqueId();

        session.getRun().unregisterMob(id);
    }
}
