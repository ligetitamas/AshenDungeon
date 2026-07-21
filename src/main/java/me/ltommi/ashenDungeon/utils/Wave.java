package me.ltommi.ashenDungeon.utils;

import io.lumine.mythic.api.exceptions.InvalidMobTypeException;
import io.lumine.mythic.bukkit.MythicBukkit;
import me.ltommi.ashenDungeon.DungeonRun;
import me.ltommi.ashenDungeon.Main;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.LivingEntity;
import org.bukkit.scheduler.BukkitTask;

import java.util.*;

public class Wave {

    private static final int BATCH_INTERVAL= 20;
    private boolean isSpawningFinished = false;
    private int index;


    private final Location teleportLocation;
    private final Map<Integer, List<MobSpawn>> batches = new HashMap<>();

    private ArrayList<BukkitTask> countdownTasks = new ArrayList<>();
    private DungeonRun dungeonRun;

    public Wave(ConfigurationSection section, int index, World world, DungeonRun dungeonRun) {

        ConfigurationSection tpSection = section.getConfigurationSection("teleport");
        this.index = index;

        this.teleportLocation = new Location(
                world,
                tpSection.getDouble("x"),
                tpSection.getDouble("y"),
                tpSection.getDouble("z")
        );

        List<Map<?, ?>> spawns = section.getMapList("spawns");

        for (Map<?, ?> mob : spawns) {

            int batch = ((Number) mob.get("batch")).intValue();

            Location loc = new Location(
                    world,
                    ((Number) mob.get("x")).doubleValue(),
                    ((Number) mob.get("y")).doubleValue(),
                    ((Number) mob.get("z")).doubleValue()
            );

            MobSpawn spawn = new MobSpawn(
                    (String) mob.get("mob"),
                    loc
            );

            batches
                    .computeIfAbsent(batch, k -> new ArrayList<>())
                    .add(spawn);
        }

        this.dungeonRun = dungeonRun;
    }

    public Location getTeleportLocation() {
        return teleportLocation;
    }

    public void spawn() {
        Set<Integer> batchIndexes = batches.keySet();
        int lastBatch = Collections.max(batches.keySet());

        for (int batch : batchIndexes) {
            List<MobSpawn> spawns = batches.get(batch);

            countdownTasks.add(Bukkit.getScheduler().runTaskLater(Main.getInstance(), () -> {
                for (MobSpawn spawn : spawns) {
                    spawnMob(spawn);
                }

                if (batch == lastBatch) {
                    isSpawningFinished = true;
                }
            }, (batch - 1)* BATCH_INTERVAL * 20L));
        }

    }

    private boolean isSafeSpawn(Location loc) {
        Block feet = loc.getBlock();
        Block head = feet.getRelative(BlockFace.UP);
        Block ground = feet.getRelative(BlockFace.DOWN);

        return ground.getType().isSolid()
                && feet.isPassable()
                && head.isPassable();
    }

    private void spawnMob(MobSpawn spawn) {
        try {
            Location loc = null;

            double radius = 1.5;
            do {
                double offsetX = (Math.random() * 2 - 1) * radius;
                double offsetZ = (Math.random() * 2 - 1) * radius;
                loc = spawn.getLocation().clone().add(offsetX, 0, offsetZ);
            }while(!isSafeSpawn(loc));

            LivingEntity entity = (LivingEntity) MythicBukkit.inst()
                    .getAPIHelper()
                    .spawnMythicMob(spawn.getMobId(), loc, 1);
            UUID id = entity.getUniqueId();
            dungeonRun.registerMob(id);
        } catch (InvalidMobTypeException e) {
            Bukkit.getLogger().info(e.toString());
        }
    }
    public boolean getIsSpawningFinished(){
        return isSpawningFinished;
    }
    public void reset(){
        for ( BukkitTask task : countdownTasks){
            if(task!=null) task.cancel();
        }
    }
    public int getIndex(){
        return index;
    }
}


