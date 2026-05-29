package me.ltommi.ashenDungeon.commands;

import me.ltommi.ashenDungeon.DungeonManager;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class DungeonCommand implements CommandExecutor {
    private DungeonManager dungeonManager;

    public DungeonCommand(DungeonManager dungeonManager){
        this.dungeonManager = dungeonManager;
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
                dungeonManager.getSession().addPlayer(player.getUniqueId());
                return true;
            }
            if(args[0].equals("leave")) {
                dungeonManager.getSession().removePlayer(player.getUniqueId());
                return true;
            }
        }

        return true;
    }
}
