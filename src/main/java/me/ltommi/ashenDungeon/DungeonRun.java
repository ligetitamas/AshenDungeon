package me.ltommi.ashenDungeon;

import me.ltommi.ashenDungeon.utils.DungeonState;
import me.ltommi.ashenDungeon.utils.Keys;
import me.ltommi.ashenDungeon.utils.Wave;
import net.md_5.bungee.api.ChatColor;
import org.bukkit.*;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.scheduler.BukkitTask;

import java.util.*;

public class DungeonRun {

    private final World dungeonWorld;
    private final int maxWave;

    private final HashMap<Integer ,Wave> waves = new HashMap<Integer, Wave>();
    private final Wave bossWave;
    private final DungeonSession session;

    private BukkitTask countdownTask;
    private Set<UUID> aliveMobs = new HashSet<>();
    private final Map<UUID, Location> returnLocations = new HashMap<>();
    private int wave = 0;
    private Wave currentWave;

    public DungeonRun(Set<UUID> players, DungeonSession session) {
        this.session = session;

        this.dungeonWorld = Bukkit.getWorld(ConfigLoader.load().getString("world"));

        YamlConfiguration config = ConfigLoader.load();

        loadWaves(config);
        ConfigurationSection bossSection = config.getConfigurationSection("boss");

        bossWave = new Wave(bossSection, dungeonWorld,this);

        this.maxWave = waves.size();
    }

    public void start() {
        session.setState(DungeonState.STARTED);
        for(UUID player : session.getPlayers()){
            savePlayerLocation(Bukkit.getPlayer(player));
        }
        nextWave();
    }

    public void nextWave() {
        wave++;

        if (wave > maxWave) {
            startBoss();
        }
        else{
            startWave();
        }
    }



    private void startWave() {
        session.setState(DungeonState.WAVE_RUNNING);
        currentWave = waves.get(wave);

        for(UUID player : session.getPlayers()){
            Bukkit.getPlayer(player).teleport(currentWave.getTeleportLocation());
        }
        countdown(()-> currentWave.spawn());


    }

    private void startBoss() {
        session.setState(DungeonState.BOSS_WAVE);

        for(UUID player : session.getPlayers()){
            Bukkit.getPlayer(player).teleport(bossWave.getTeleportLocation());
        }

        countdown(()-> bossWave.spawn());

    }

    public void completeWave() {
        for(UUID player : session.getPlayers()){
            Bukkit.getPlayer(player).sendMessage("Kövi wave");
        }

        nextWave();
    }

    public void finishBoss() {
        session.setState(DungeonState.ENDING);

        for(UUID player : session.getPlayers()){
            Bukkit.getPlayer(player).sendMessage("Nyertél");
            restorePlayerLocation(Bukkit.getPlayer(player));
        }

        end();
    }

    public void end() {
        session.setState(DungeonState.COMPLETED);
        session.reset();
    }

    private void loadWaves(YamlConfiguration config){
        ConfigurationSection waveSection = config.getConfigurationSection("waves");

        for (String key : waveSection.getKeys(false)) {
            waves.put(Integer.parseInt(key), new Wave(waveSection.getConfigurationSection(key),dungeonWorld, this));
        }
    }

    public void reset(){
        if(countdownTask != null) countdownTask.cancel();
        currentWave.reset();
        clearMobs();
    }


    private void countdown(Runnable afterCountdown) {

        final int seconds = 6;

        countdownTask = Bukkit.getScheduler().runTaskTimer(
                Main.getInstance(),
                new Runnable() {

                    int timeLeft = seconds;

                    @Override
                    public void run() {

                        if (timeLeft <= 0) {
                            countdownTask.cancel();
                            countdownTask = null;

                            afterCountdown.run();
                            return;
                        }

                        for(UUID player :session.getPlayers()){
                            showCountdown(Bukkit.getPlayer(player), timeLeft);
                        }

                        timeLeft--;
                    }
                },
                0L,
                20L
        );
    }

    private void showCountdown(Player player, int countdown){
        if(countdown%5!=0 && countdown > 5) return;

        player.sendTitle(
                ChatColor.RED+"GOD IS COMING:",
                ChatColor.GREEN+""+countdown,
                0,
                20,
                10
        );

        player.playSound(
                player.getLocation(),
                Sound.BLOCK_NOTE_BLOCK_HAT,
                1.0f,
                1.0f
        );
    }

    public void registerMob(UUID id){
        aliveMobs.add(id);
    }

    public void unregisterMob(UUID id){
        aliveMobs.remove(id);

        if (aliveMobs.size() <= 5) {
            aliveMobs.removeIf(uuid -> Bukkit.getEntity(uuid) == null);
        }


        if(isWaveComplete(currentWave) && session.getState()!= DungeonState.ENDING){
            if(session.getState()== DungeonState.BOSS_WAVE){
                finishBoss();
            }
            else{
                completeWave();
            }
        }
    }

    private boolean isWaveComplete(Wave wave){
        if(!session.getPlayers().isEmpty() && wave.getIsSpawningFinished() && aliveMobs.isEmpty() ){
            return true;
        }
        return false;
    }
    public void clearMobs(){
        for(UUID mob : new HashSet<>(aliveMobs)){
            LivingEntity entity = (LivingEntity)Bukkit.getEntity(mob);
            entity.getPersistentDataContainer().set(
                    Keys.CLEANUP,
                    PersistentDataType.BYTE,
                    (byte) 1
            );

            entity.setHealth(0);
        }
    }

    public void savePlayerLocation(Player player) {
        returnLocations.put(
                player.getUniqueId(),
                player.getLocation().clone()
        );
    }

    public void restorePlayerLocation(Player player) {
        Location loc = returnLocations.remove(player.getUniqueId());

        if (loc != null) {
            player.teleport(loc);
        }
    }
}