package me.ltommi.ashenDungeon;

import me.ltommi.ashenDungeon.utils.DungeonState;
import net.md_5.bungee.api.ChatColor;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class DungeonSession {

    private DungeonRun run = null;

    private final Set<UUID> players;
    private DungeonState state;
    private BukkitTask countdownTask;
    private static final int COUNTDOWN_TIME = 5;
    private int countdown;

    public DungeonSession(){
        this.players = new HashSet<>();
        this.state = DungeonState.EMPTY;
    }

    public void addPlayer(UUID player){
        if(state != DungeonState.EMPTY && state != DungeonState.COUNTDOWN) return;

        players.add(player);

        if(state == DungeonState.EMPTY){
            state = DungeonState.COUNTDOWN;
            startCountdown();
        }
    }

    public void removePlayer(UUID player){
        players.remove(player);

        if(players.isEmpty()){
            state = DungeonState.ENDING;
            reset();
        }
    }
    public Set<UUID> getPlayers(){
        return players;
    }

    public void reset(){
        players.clear();
        if (run!=null) run.reset();
        run = null;
        state = DungeonState.EMPTY;
        cancelCountdown();
    }

    private void startCountdown(){

        countdown = COUNTDOWN_TIME;

        countdownTask = Bukkit.getScheduler().runTaskTimer(Main.getInstance(), () -> {

            if (players.isEmpty()) {
                reset();
                return;
            }

            for (UUID uuid : players) {
                Player player = Bukkit.getPlayer(uuid);
                showCountdown(player);
            }

            if (countdown <= 0) {
                countdownTask.cancel();
                countdownTask = null;

                startDungeon();
                return;
            }

            countdown--;
        }, 0L, 20L);
    }

    private void cancelCountdown(){
        if(countdownTask != null){
            countdownTask.cancel();
            countdownTask = null;
        }
    }

    private void startDungeon(){
        for (UUID uuid : players) {
            Player player = Bukkit.getPlayer(uuid);
            player.sendTitle(
                    ChatColor.RED+"GOD IS HERE",
                    "",
                    0,
                    20,
                    10
            );
        }

        run = new DungeonRun(players,this);
        run.start();
    }

    private void showCountdown(Player player){
        if(countdown%10!=0 && countdown > 10) return;

        player.sendTitle(
                ChatColor.RED+"GOD IS COMING:",
                ChatColor.RED+""+countdown,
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

    public void setState(DungeonState state){
        this.state = state;
    }
    public DungeonState getState(){
        return state;
    }
    public DungeonRun getRun(){
        return run;
    }
}


