package com.example.icefruit.ability;

/** Balance table, shared by server logic and the HUD. Cooldowns are in ticks. */
public enum Ability {
    SPEARS("Ice Spears", 15, 100, 1),
    SURGE("Ice Surge", 20, 160, 10),
    BIRD("Ice Bird", 30, 240, 25),
    EPOCH("Glacial Epoch", 50, 500, 50),
    SKATE("Ice Skating", 10, 20, 1);

    public final String title;
    public final int energy, cooldown, mastery;

    Ability(String title, int energy, int cooldown, int mastery) {
        this.title = title;
        this.energy = energy;
        this.cooldown = cooldown;
        this.mastery = mastery;
    }
}
