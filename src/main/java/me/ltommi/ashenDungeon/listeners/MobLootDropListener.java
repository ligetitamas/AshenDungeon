package me.ltommi.ashenDungeon.listeners;

import io.lumine.mythic.bukkit.events.MythicMobLootDropEvent;
import me.ltommi.ashenDungeon.utils.Keys;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.persistence.PersistentDataType;

public class MobLootDropListener implements Listener {
    @EventHandler
    public void onMythicLoot(MythicMobLootDropEvent event) {
        LivingEntity entity = (LivingEntity)event.getEntity();
        if (entity.getPersistentDataContainer().has(Keys.CLEANUP, PersistentDataType.BYTE)) {
            event.setExp(0);
        }
    }
}




