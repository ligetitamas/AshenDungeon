package me.ltommi.ashenDungeon;

import me.ltommi.ashenCore.modules.TextFormatter;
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
    private static final int COUNTDOWN_TIME = 60;
    private static final int MAX_PLAYERS = 6;
    private int countdown;

    public DungeonSession(){
        this.players = new HashSet<>();
        this.state = DungeonState.EMPTY;
    }

    public void addPlayer(UUID player){
        if(state != DungeonState.EMPTY && state != DungeonState.COUNTDOWN) {
            Bukkit.getPlayer(player).sendMessage(TextFormatter.Format("&#2A2B2A&l[ &#FA9358&lDungeon &#2A2B2A&l] &r&cSikertelen csatlakozás. A dungeon már elindult!"));
            return;
        }

        if(players.contains(player)){
            Bukkit.getPlayer(player).sendMessage(TextFormatter.Format("&#2A2B2A&l[ &#FA9358&lDungeon &#2A2B2A&l] &r&cMár csatlakoztál a dungeonhöz!"));
            return;
        }

        if(players.size()>= MAX_PLAYERS){
            Bukkit.getPlayer(player).sendMessage(TextFormatter.Format("&#2A2B2A&l[ &#FA9358&lDungeon &#2A2B2A&l] &r&cA dungeon megtelt!"));
            return;
        }
        for(UUID lobbyPlayer : players){
            Bukkit.getPlayer(lobbyPlayer).sendMessage(TextFormatter.Format("&#2A2B2A&l[ &#FA9358&lDungeon &#2A2B2A&l] &r&a"+Bukkit.getPlayer(player).getName()+" csatlakozott a dungeonbe["+ (players.size()+1)+"/"+MAX_PLAYERS+"]"));
        }

        players.add(player);

        Bukkit.getPlayer(player).sendMessage(TextFormatter.Format("&#2A2B2A&l[ &#FA9358&lDungeon &#2A2B2A&l] &r&aSikeresen csatlakoztál! ["+ players.size()+"/"+MAX_PLAYERS+"]"));

        if(state == DungeonState.EMPTY){
            startCountdown();
        }
    }

    public void removePlayer(UUID player){
        if(!players.contains(player)){
            Bukkit.getPlayer(player).sendMessage(TextFormatter.Format("&#2A2B2A&l[ &#FA9358&lDungeon &#2A2B2A&l] &r&cSikertelen kilépés. Nem vagy a dungeonben!"));
            return;
        }

        players.remove(player);

        for(UUID lobbyPlayer : players){
            Bukkit.getPlayer(lobbyPlayer).sendMessage(TextFormatter.Format("&#2A2B2A&l[ &#FA9358&lDungeon &#2A2B2A&l] &r&c"+Bukkit.getPlayer(player).getName()+" kilépett a dungeonből["+ (players.size()+1)+"/"+MAX_PLAYERS+"]"));
        }

        Bukkit.getPlayer(player).sendMessage(TextFormatter.Format("&#2A2B2A&l[ &#FA9358&lDungeon &#2A2B2A&l] &r&aElhagytad a dungeont."));

        if(state == DungeonState.NORMAL_WAVE || state == DungeonState.BOSS_WAVE){
            run.restorePlayerLocation(Bukkit.getPlayer(player));
        }

        if(players.isEmpty()){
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
        state = DungeonState.COUNTDOWN;

        Bukkit.broadcastMessage(TextFormatter.Format("&#2A2B2A&l[ &#FA9358&lDungeon &#2A2B2A&l] &r&#FFC971Hamarosan egy új dungeon kör kezdődik! Belépéshez használd a &#FA9358&l/dungeon join &#FFC971parancsot."));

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

        run = new DungeonRun(this);
        run.start();
    }

    private void showCountdown(Player player){
        if(countdown%10!=0 && countdown > 10) return;

        player.sendTitle(
                ChatColor.RED+"Dungeon indul:",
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


