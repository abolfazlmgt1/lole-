
package dev.mgt;

public enum Module {

    SPRINT("Sprint", "Movement"),
    FLY("Fly", "Movement"),
    FAST_FLY("Fast Fly", "Movement"),
    SPEED("Speed", "Movement"),
    STEP("Step", "Movement"),
    NOFALL("No Fall", "Movement"),

    KILL_AURA("Mob KillAura", "Combat"),
    ONE_HIT("One Hit Mobs", "Combat"),
    CHASE("Mob Chase", "Combat"),

    FULLBRIGHT("Fullbright", "Visuals"),
    PLAYER_ESP("Player ESP", "Visuals"),
    MOB_ESP("Mob ESP", "Visuals"),
    ITEM_ESP("Item ESP", "Visuals"),

    AUTO_TOTEM("Auto Totem", "Combat"),
    JETPACK("Jetpack", "Movement"),
    JESUS("Jesus", "Movement"),
    SCAFFOLD("Scaffold", "World");

    public final String title;
    public final String category;

    public boolean enabled;
    public int key = -1;

    Module(String title, String category) {
        this.title = title;
        this.category = category;
    }
}
