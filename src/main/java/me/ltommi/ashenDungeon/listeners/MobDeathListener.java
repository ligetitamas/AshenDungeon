package me.ltommi.ashenDungeon.listeners;

import io.lumine.mythic.bukkit.events.MythicMobDeathEvent;
import me.ltommi.ashenDungeon.DungeonSession;
import me.ltommi.ashenDungeon.utils.Keys;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.persistence.PersistentDataType;

import java.util.UUID;

public class MobDeathListener implements Listener {
    private DungeonSession session;

    public MobDeathListener(DungeonSession session){
        this.session = session;
    }

    @EventHandler
    public void onMobDeath(MythicMobDeathEvent event) {
        if (session.getRun() == null) return;

        LivingEntity entity = (LivingEntity)event.getEntity();
        UUID id = entity.getUniqueId();

        if (entity.getPersistentDataContainer().has(Keys.CLEANUP, PersistentDataType.BYTE)) {
            event.getDrops().clear();
        }

        session.getRun().unregisterMob(id);
    }
}
