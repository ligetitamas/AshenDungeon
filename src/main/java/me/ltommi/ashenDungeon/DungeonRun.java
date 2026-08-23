package me.ltommi.ashenDungeon;

import me.ltommi.ashenCore.modules.ConfigManager;
import me.ltommi.ashenCore.modules.TextFormatter;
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



    private static final int COUNTDOWN_TIME = 10;

    public DungeonRun(DungeonSession session) {
        YamlConfiguration config = Main.getInstance().getConfigManager().loadConfig("config.yml");

        this.session = session;
        this.dungeonWorld = Bukkit.getWorld(config.getString("world"));



        loadWaves(config);
        ConfigurationSection bossSection = config.getConfigurationSection("boss");

        bossWave = new Wave(bossSection, 5, dungeonWorld,this);

        this.maxWave = waves.size();
    }

    public void start() {
        for(UUID uuid : session.getPlayers()){
            Player player = Bukkit.getPlayer(uuid);
            savePlayerLocation(player);

            player.sendTitle(
                    ChatColor.RED+"A SÖTÉTSÉG FELÉBRED",
                    "",
                    0,
                    20,
                    10
            );
            player.playSound(
                    player.getLocation(),
                    Sound.BLOCK_SCULK_SHRIEKER_SHRIEK,
                    1.0f,
                    1.0f
            );
        }
        nextWave();
    }

    public void nextWave() {
        wave++;

        if(wave == 1){
           startWave();
        }
        else if(wave > maxWave){
            countdown(()-> startBoss());
        }
        else{
            countdown(()-> startWave());
        }
    }

    private void startWave() {
        session.setState(DungeonState.NORMAL_WAVE);
        currentWave = waves.get(wave);

        for(UUID player : session.getPlayers()){
            Bukkit.getPlayer(player).teleport(currentWave.getTeleportLocation());
            showNextLevel(Bukkit.getPlayer(player));

        }
        Bukkit.getScheduler().runTaskLater(Main.getInstance(), () -> {
            currentWave.spawn();
        }, 60L);

    }

    private void startBoss() {
        session.setState(DungeonState.BOSS_WAVE);

        for(UUID player : session.getPlayers()){
            Bukkit.getPlayer(player).teleport(bossWave.getTeleportLocation());
            showBossLevel(Bukkit.getPlayer(player));
        }
        Bukkit.getScheduler().runTaskLater(Main.getInstance(), () -> {
            bossWave.spawn();
        }, 60L);


    }

    public void completeWave() {
        for(UUID player : session.getPlayers()){

            Bukkit.getPlayer(player).sendMessage(TextFormatter.Format("&#2A2B2A&l[ &#FA9358&lDungeon &#2A2B2A&l] &r&aSikeresen teljesítettétek a szintet!"));
        }

        nextWave();
    }

    public void finishBoss() {

        for(UUID uuid : session.getPlayers()){
            Player player = Bukkit.getPlayer(uuid);
            player.playSound(
                    player.getLocation(),
                    Sound.UI_TOAST_CHALLENGE_COMPLETE,
                    1.0f,
                    1.0f
            );
            player.sendMessage(TextFormatter.Format("&#2A2B2A&l[ &#FA9358&lDungeon &#2A2B2A&l] &r&aGratulálok, legyőztétek a bosst és teljesítettétek a dungeont!"));
            Main.getInstance().getCache().addCompleted(player.getUniqueId());
            Bukkit.getLogger().info("[ASHENDUNGEON-DATA] ADD "+player.getName());

            Bukkit.getScheduler().runTaskLater(Main.getInstance(), () -> {
                restorePlayerLocation(player);
            }, 300L);



        }

        end();
    }

    public void end() {
        session.reset();
    }

    private void loadWaves(YamlConfiguration config){
        ConfigurationSection waveSection = config.getConfigurationSection("waves");

        for (String key : waveSection.getKeys(false)) {
            waves.put(Integer.parseInt(key), new Wave(waveSection.getConfigurationSection(key),Integer.parseInt(key),dungeonWorld, this));
        }
    }

    public void reset(){
        if(countdownTask != null) countdownTask.cancel();
        if(currentWave != null) currentWave.reset();

        clearMobs();
    }


    private void countdown(Runnable afterCountdown) {


        countdownTask = Bukkit.getScheduler().runTaskTimer(
                Main.getInstance(),
                new Runnable() {

                    int timeLeft = COUNTDOWN_TIME;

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
                20L,
                20L
        );
    }

    private void showNextLevel(Player player){
        player.sendTitle(
                ChatColor.RED+""+currentWave.getIndex(),
                "",
                0,
                20,
                10
        );

        player.playSound(
                player.getLocation(),
                Sound.ENTITY_PLAYER_LEVELUP,
                1.0f,
                1.0f
        );
    }

    private void showBossLevel(Player player){
        player.sendTitle(
                ChatColor.RED+"UTOLSÓ SZINT",
                "",
                0,
                20,
                10
        );

        player.playSound(
                player.getLocation(),
                Sound.ITEM_GOAT_HORN_SOUND_6,
                1.0f,
                1.0f
        );
    }



    private void showCountdown(Player player, int countdown){
        if(countdown%5!=0 && countdown > 5) return;

        player.sendTitle(
                ChatColor.RED+"Következő Szint",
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

        if(!session.getPlayers().isEmpty() && wave.getIsSpawningFinished() && aliveMobs.isEmpty() ){
            return true;
        }
        return false;
    }
    public void clearMobs(){
        for(UUID mob : new HashSet<>(aliveMobs)){
            LivingEntity entity = (LivingEntity)Bukkit.getEntity(mob);

            entity.remove();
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