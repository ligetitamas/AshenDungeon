package me.ltommi.ashenDungeon;

import me.ltommi.ashenCore.modules.DatabaseManager;
import org.bukkit.Bukkit;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class PlayerDataCache {
    private final Map<UUID, Integer> cache = new HashMap<>();

    private final DatabaseManager db;

    public PlayerDataCache(DatabaseManager database) {
        this.db = database;
    }

    public void load(UUID uuid) {

        List<Integer> result = db.query(
                """
                SELECT completed_dungeons
                FROM ashenDungeon_player_data
                WHERE uuid=?
                """,
                rs -> rs.getInt("completed_dungeons"),
                uuid.toString()
        );

        int completed = result.isEmpty() ? 0 : result.getFirst();
        cache.put(uuid, completed);
        Bukkit.getLogger().info("[ASHENDUNGEON-DATA] LOAD "+ Bukkit.getPlayer(uuid).getName()+" | wins: "+cache.get(uuid));
    }
    public void loadAll() {
        Bukkit.getOnlinePlayers().forEach(player -> load(player.getUniqueId()));
    }

    public void save(UUID uuid) {

        int completed = cache.getOrDefault(uuid, 0);

        db.execute(
                """
                INSERT INTO ashenDungeon_player_data(uuid, completed_dungeons)
                VALUES(?, ?)
                ON DUPLICATE KEY UPDATE completed_dungeons=?
                """,
                uuid.toString(),
                completed,
                completed
        );
        Bukkit.getLogger().info("[ASHENDUNGEON-DATA] SAVE "+ Bukkit.getPlayer(uuid).getName()+" | wins: "+completed);
        cache.remove(uuid);
    }

    public int getCompleted(UUID uuid) {
        return cache.getOrDefault(uuid, 0);
    }


    public void addCompleted(UUID uuid) {
        cache.put(uuid, getCompleted(uuid) + 1);
        Bukkit.getLogger().info("[ASHENDUNGEON-DATA] "+ Bukkit.getPlayer(uuid).getName()+" | wins: "+cache.get(uuid));
    }

    public void saveAll() {
        for (UUID uuid : List.copyOf(cache.keySet())) {
            save(uuid);
        }
    }
}
