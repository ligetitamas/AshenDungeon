package me.ltommi.ashenDungeon;

public class DungeonManager {

    private DungeonSession session;

    public DungeonManager() {
        this.session = new DungeonSession();
    }

    public DungeonSession getSession() {
        return session;
    }
}
