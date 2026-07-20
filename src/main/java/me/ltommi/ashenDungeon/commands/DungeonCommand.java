package me.ltommi.ashenDungeon.commands;
import io.lumine.mythic.bukkit.utils.adventure.platform.bukkit.BukkitAudiences;
import me.ltommi.ashenDungeon.DungeonSession;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class DungeonCommand implements CommandExecutor {
    private DungeonSession session;

    public DungeonCommand(DungeonSession session){
        this.session = session;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if(!(sender instanceof Player)){
            sender.sendMessage("Command only can be run ingame");
            return true;
        }
        Player player = (Player)sender;

        if(args.length == 1){
            if(args[0].equals("join")) {
                session.addPlayer(player.getUniqueId());
                return true;
            }
            if(args[0].equals("leave")) {
                session.removePlayer(player.getUniqueId());
                return true;
            }
        }

        return true;
    }
}
