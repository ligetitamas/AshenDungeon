package me.ltommi.ashenDungeon;

import me.ltommi.ashenDungeon.utils.DungeonState;
import me.ltommi.ashenDungeon.utils.Wave;
import net.md_5.bungee.api.ChatColor;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;

import java.util.*;

public class DungeonRun {

    private final World dungeonWorld;
    private final int maxWave;

    private final HashMap<Integer ,Wave> waves = new HashMap<Integer, Wave>();
    private final Wave bossWave;
    private final Set<UUID> players;
    private final DungeonSession session;

    private BukkitTask countdownTask;
    private Set<UUID> aliveMobs = new HashSet<>();
    private int wave = 0;
    private Wave currentWave;

    public DungeonRun(Set<UUID> players, DungeonSession session) {
        this.players = new HashSet<>(players);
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

        for(UUID player : players){
            Bukkit.getPlayer(player).teleport(currentWave.getTeleportLocation());
        }
        countdown(()-> currentWave.spawn());


    }

    private void startBoss() {
        session.setState(DungeonState.BOSS_WAVE);

        for(UUID player : players){
            Bukkit.getPlayer(player).teleport(bossWave.getTeleportLocation());
        }

        countdown(()-> bossWave.spawn());

    }

    public void completeWave() {
        for(UUID player : players){
            Bukkit.getPlayer(player).sendMessage("Kövi wave");
        }

        nextWave();
    }

    public void finishBoss() {
        session.setState(DungeonState.ENDING);

        for(UUID player : players){
            Bukkit.getPlayer(player).sendMessage("Nyertél");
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

                        for(UUID player : players){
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

        if(isWaveComplete(currentWave)){
            if(session.getState()== DungeonState.BOSS_WAVE){
                finishBoss();
            }
            else{
                completeWave();
            }
        }
    }

    private boolean isWaveComplete(Wave wave){
        if(!players.isEmpty() && wave.getIsSpawningFinished() && aliveMobs.isEmpty() ){
            return true;
        }
        return false;
    }
    public void clearMobs(){
        Bukkit.getLogger().info("wroooom");
        for(UUID mob : aliveMobs){
            Bukkit.getLogger().info("mob");
            LivingEntity entity = (LivingEntity)Bukkit.getEntity(mob);
            entity.setHealth(0);
        }
    }
}