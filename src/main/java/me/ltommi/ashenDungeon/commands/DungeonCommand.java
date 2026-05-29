package me.ltommi.ashenDungeon.commands;

import me.ltommi.ashenDungeon.DungeonSession;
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
