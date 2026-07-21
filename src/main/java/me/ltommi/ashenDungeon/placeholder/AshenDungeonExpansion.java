package me.ltommi.ashenDungeon.placeholder;

import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import me.ltommi.ashenDungeon.Main;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class AshenDungeonExpansion extends PlaceholderExpansion {
    @Override
    public @NotNull String getIdentifier() {
        return "ashenDungeon";
    }

    @Override
    public @NotNull String getAuthor() {
        return "ltommi";
    }

    @Override
    public @NotNull String getVersion() {
        return "1.0";
    }

    @Override
    public boolean persist() {
        return true;
    }

    @Override
    public String onPlaceholderRequest(Player player, @NotNull String params) {
        if (params.equalsIgnoreCase("wins")) {
            int wins = Main.getInstance().getCache().getCompleted(player.getUniqueId());
            return String.valueOf(wins);
        }
        return null;
    }
}
